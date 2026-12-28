import {canWrite, pageUrl, wholeNumber, request} from "./client.mjs";
const $ = id => document.getElementById(id);
const labels = {courses:"Course",students:"Student",instructors:"Instructor",enrollments:"Enrollment"};
const columns = {courses:[["code","Code"],["title","Course"],["instructorName","Instructor"],["capacity","Capacity"]],students:[["id","ID"],["name","Name"],["email","Email"]],instructors:[["id","ID"],["name","Name"],["email","Email"]],enrollments:[["studentName","Student"],["courseTitle","Course"],["grade","Grade"]]};
let session, view="courses", page=0, last=true, currentAction, selection, generation=0;
function cell(tr,text,tag="td") {const el=document.createElement(tag);el.textContent=text ?? "—";tr.append(el);return el;}
function button(title,action,cls="secondary"){const b=document.createElement("button");b.type="button";b.textContent=title;b.className=cls;b.addEventListener("click",action);return b;}
function message(text="",error=false){$("status").textContent=text;$("status").classList.toggle("error",error);}
async function api(path, options={}) {
    try{return await request(path,{...options,session});}
    catch(e){if(e.status===401) location.assign("/login");throw e;}
}
async function load(){
    const stamp=++generation, resource=view, currentPage=page, term=$("search").value;
    message("Loading…");
    try{
        const [summary,data,available]=await Promise.all([api("/api/summary"),api(pageUrl(resource,currentPage,term)),api("/api/courses/availability?size=10")]);
        if(stamp!==generation)return;
        for(const key of Object.keys(summary))$("stat-"+key).textContent=summary[key];
        last=data.last;
        $("result-count").textContent=data.totalElements+" records";
        $("page-label").textContent="Page "+(data.page+1)+" of "+Math.max(data.totalPages,1);
        $("prev").disabled=page===0;$("next").disabled=last;
        const head=document.createElement("tr");columns[resource].forEach(([,name])=>cell(head,name,"th"));cell(head,"Actions","th");$("table-head").replaceChildren(head);
        $("table-body").replaceChildren();
        for(const row of data.content){
            const tr=document.createElement("tr");
            columns[resource].forEach(([key])=>cell(tr,row[key] ?? (key==="grade"?"Not graded":"—")));
            const actions=cell(tr,"");
            if(resource==="enrollments" && canWrite(session.role,resource,"grade"))actions.append(button("Grade",()=>openEditor("grade",row)));
            if(resource!=="enrollments" && canWrite(session.role,resource,"edit"))actions.append(button("Edit",()=>openEditor("edit",row)));
            if(canWrite(session.role,resource,"delete"))actions.append(button(resource==="enrollments"?"Cancel":"Delete",()=>remove(resource,row),"danger"));
            if(!actions.children.length)actions.textContent="Read only";
            $("table-body").append(tr);
        }
        if(!data.content.length){const tr=document.createElement("tr"), td=cell(tr,"No matching records.");td.colSpan=columns[resource].length+1;td.className="empty";$("table-body").append(tr);}
        $("availability").replaceChildren();
        for(const row of available.content){const el=document.createElement("div");el.className="seat";const name=document.createElement("strong");name.textContent=row.title;const details=document.createElement("small");details.textContent=row.available+" seats available · "+row.enrolled+"/"+row.capacity+" enrolled";const bar=document.createElement("progress");bar.max=row.capacity;bar.value=row.enrolled;el.append(name,details,bar);$("availability").append(el);}
        if(!available.content.length)$("availability").textContent="No courses found.";
        message();
    }catch(e){if(stamp===generation) message(e.message,true);}
}
function addField(name,title,type,value="",opts={}){
    const label=document.createElement("label");label.textContent=title;
    const el=document.createElement(type==="select"?"select":"input");el.name=name;el.required=true;
    if(type==="select"){for(const item of opts.items){const option=document.createElement("option");option.value=item.id;option.textContent=item.name||item.title;el.append(option);}}
    else{el.type=type;Object.assign(el,opts);}
    if(value!==undefined&&value!==null&&value!=="")el.value=String(value);
    label.append(el);$("fields").append(label);return el;
}
async function all(resource){
    const result=[];let p=0;
    while(true){const data=await api("/api/"+resource+"?size=100&page="+p);result.push(...data.content);if(data.last)return result;p++;}
}
async function openEditor(action,row={}){
    currentAction=action;selection=row;$("fields").replaceChildren();$("form-error").textContent="";
    $("dialog-title").textContent=(action==="create"?"Add ":action==="grade"?"Record grade for ":"Edit ")+labels[view].toLowerCase();
    $("save").disabled=true;$("editor").showModal();
    try{
        if(action==="grade")addField("grade","Grade (0–100)","number",row.grade,{min:0,max:100,step:1});
        else if(view==="courses"){
            addField("code","Course code","text",row.code,{minLength:3,maxLength:20,pattern:"[A-Za-z0-9-]{3,20}"});
            addField("title","Course title","text",row.title,{minLength:3,maxLength:120});
            addField("capacity","Seat capacity","number",row.capacity??20,{min:1,max:500,step:1});
            addField("instructorId","Instructor","select",row.instructorId,{items:await all("instructors")});
        }else if(view==="enrollments"){
            const [students,courses]=await Promise.all([all("students"),all("courses")]);
            addField("studentId","Student","select","",{items:students});
            addField("courseId","Course","select","",{items:courses});
        }else{
            addField("name","Full name","text",row.name,{minLength:2,maxLength:100});
            addField("email","Email","email",row.email,{maxLength:180});
        }
        $("save").disabled=false;
    }catch(e){$("form-error").textContent=e.message;}
}
$("edit-form").addEventListener("submit",async e=>{
    e.preventDefault();$("save").disabled=true;
    try{
        const data=Object.fromEntries(new FormData(e.currentTarget));
        for(const key of ["capacity","grade","instructorId","studentId","courseId"])if(key in data)data[key]=wholeNumber(data[key],key==="grade"?0:1,key==="grade"?100:key==="capacity"?500:Number.MAX_SAFE_INTEGER);
        const method=currentAction==="create"?"POST":currentAction==="grade"?"PATCH":"PUT";
        const path="/api/"+view+(currentAction==="create"?"":"/"+selection.id+(currentAction==="grade"?"/grade":""));
        await api(path,{method,body:data});$("editor").close();await load();message("Record saved.");
    }catch(e){$("form-error").textContent=e.message;}finally{$("save").disabled=false;}
});
async function remove(resource,row){
    if(!confirm("Remove this "+labels[resource].toLowerCase()+"?"))return;
    try{await api("/api/"+resource+"/"+row.id,{method:"DELETE"});if(page>0)page=0;await load();message("Record removed.");}catch(e){message(e.message,true);}
}
function switchView(resource){view=resource;page=0;$("search").value="";$("view-title").textContent=resource[0].toUpperCase()+resource.slice(1);
    $("view-description").textContent={courses:"Browse and manage the course catalog.",students:"Browse learner profiles.",instructors:"Manage instructor records.",enrollments:"Track registrations and grades."}[view];
    $("filter").hidden=view==="enrollments";$("filter").style.display=view==="enrollments"?"none":"flex";$("search").placeholder="Search "+(view==="courses"?"course title":"name")+"…";
    $("add").textContent="Add "+labels[view].toLowerCase();$("add").hidden=!canWrite(session.role,view);
    document.querySelectorAll("#nav button").forEach(b=>b.classList.toggle("active",b.dataset.view===view));load();}
$("close").addEventListener("click",()=>$("editor").close());$("add").addEventListener("click",()=>openEditor("create"));$("refresh").addEventListener("click",load);
$("filter").addEventListener("submit",e=>{e.preventDefault();page=0;load();});$("prev").addEventListener("click",()=>{if(page>0){page--;load();}});$("next").addEventListener("click",()=>{if(!last){page++;load();}});
document.querySelectorAll("#nav button").forEach(b=>b.addEventListener("click",()=>switchView(b.dataset.view)));
$("logout").addEventListener("click",()=>{const form=document.createElement("form");form.method="POST";form.action="/logout";const input=document.createElement("input");input.type="hidden";input.name="_csrf";input.value=session.csrfToken;form.append(input);document.body.append(form);form.submit();});
try{session=await api("/api/session");$("account").textContent=session.username+" · "+session.role;switchView("courses");}catch(e){message(e.message,true);}
