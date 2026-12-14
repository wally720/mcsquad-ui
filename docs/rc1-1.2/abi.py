"""Compare public/protected declarations and JVM descriptors using the JDK."""

from pathlib import Path
import re
import subprocess
from zipfile import ZipFile


def api(jar, classes):
    output = subprocess.check_output(
        ["javap", "-protected", "-s", "-classpath", str(jar), *classes], text=True
    )
    result = {}
    for block in output.split("Compiled from ")[1:]:
        lines = block.splitlines()
        header = lines[1]
        if not re.match(r"(public|protected) ", header):
            continue
        name = re.search(r"\b(?:class|interface|enum) ([\w.$]+)", header)[1]
        result[name] = {
            (line.strip(), lines[i + 1].strip() if "descriptor:" in lines[i + 1] else "")
            for i, line in enumerate(lines)
            if line.startswith(("  public ", "  protected "))
        } | {(header, "")}
    return result


def classes(jar):
    with ZipFile(jar) as archive:
        return sorted(
            name[:-6].replace("/", ".")
            for name in archive.namelist()
            if name.startswith("com/mcsquad/ui/") and name.endswith(".class")
        )


def main():
    root = Path(__file__).resolve().parents[2] / "artifacts"
    candidate = root / "mcsquad-ui-1.2.0-rc.1.jar"
    current = api(candidate, classes(candidate))
    failed = False
    for version in ("1.0.0", "1.0.1", "1.1.0"):
        jar = root / f"mcsquad-ui-{version}.jar"
        baseline = api(jar, classes(jar))
        missing = [(name, item) for name, items in baseline.items()
                   for item in sorted(items - current.get(name, set()))]
        print(f"{version} -> 1.2.0-rc.1: {len(baseline)} types, "
              f"{sum(len(items) - 1 for items in baseline.values())} members, "
              f"{len(missing)} missing or changed declarations")
        for name, item in missing:
            print(f"  {name}: {' '.join(item)}")
        if version == "1.1.0":
            for name, items in current.items():
                for item in sorted(items - baseline.get(name, set())):
                    print(f"  Added {name}: {' '.join(item)}")
        failed |= bool(missing)
    return int(failed)


if __name__ == "__main__":
    raise SystemExit(main())
