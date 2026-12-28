from pathlib import Path
import tempfile, subprocess, sys, shutil
root = Path(__file__).resolve().parents[1]
with tempfile.TemporaryDirectory() as temp:
    compiler = ["javac"] if shutil.which("javac") else ["java", "-m", "jdk.compiler/com.sun.tools.javac.Main"]
    subprocess.run(compiler + ["-d", temp, str(root/"src/main/java/com/coursehub/model/EnrollmentPolicy.java"), str(root/"tools/PolicyProbe.java")], check=True)
    sys.exit(subprocess.run(["java", "-cp", temp, "PolicyProbe"]).returncode)
