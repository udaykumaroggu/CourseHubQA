export function canWrite(role, resource, action = "create") {
    if (role === "ADMIN") return true;
    return role === "REGISTRAR" && resource === "enrollments" && ["create","delete"].includes(action);
}
export function pageUrl(resource, page, search = "") {
    const p = new URLSearchParams({page: String(page), size: "10"});
    if (search.trim() && resource !== "enrollments") p.set("search", search.trim());
    return "/api/" + resource + "?" + p;
}
export function wholeNumber(value, min, max) {
    const n = Number(value);
    if (String(value).trim() === "" || !Number.isSafeInteger(n) || n < min || n > max) throw new Error("Enter a whole number from " + min + " to " + max + ".");
    return n;
}
export async function request(path, { method = "GET", body, session } = {}, fetcher = globalThis.fetch) {
    const headers = {Accept: "application/json"};
    if (body !== undefined) headers["Content-Type"] = "application/json";
    if (!["GET","HEAD"].includes(method) && session) headers[session.csrfHeader] = session.csrfToken;
    const response = await fetcher(path, {method, headers, credentials: "same-origin", ...(body !== undefined ? {body: JSON.stringify(body)} : {})});
    if (response.status === 204) return null;
    let data;
    try { data = await response.json(); } catch { data = null; }
    if (!response.ok) {
        const error = new Error(data?.message || "Request failed (" + response.status + ").");
        error.status = response.status;
        throw error;
    }
    return data;
}
