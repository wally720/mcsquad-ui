from pathlib import Path
from hashlib import sha256
from zipfile import ZipFile
from xml.etree import ElementTree as ET

name = 'mcsquad-ui-1.0.0-beta.2.jar'
jar = Path('artifacts') / name
dist = Path('maven/com/mcsquad/mcsquad-ui/1.0.0-beta.2')
assert jar.read_bytes()==(dist/name).read_bytes()
for ext in ('jar','module','pom'):
    path = (dist/name).with_suffix('.'+ext)
    assert sha256(path.read_bytes()).hexdigest()==Path(str(path)+'.sha256').read_text().strip()
with ZipFile(jar) as z:
    assert z.testzip() is None
    assert '1.0.0-beta.2' in z.read('META-INF/neoforge.mods.toml').decode()
    assert not any(s.startswith(('Probe','Sampler','demo/','org/junit')) for s in z.namelist())
tests = [ET.parse(p).getroot() for p in sorted(Path('build/test-results/test').glob('TEST-*.xml'))]
assert [sum(int(r.get(k)) for r in tests) for k in ['tests','skipped','errors','failures']]==[69,0,0,0]
print(name,sha256(jar.read_bytes()).hexdigest(),'69 tests OK')
with ZipFile('artifacts/mcsquad-ui-1.0.0-beta.1.jar') as old, ZipFile(jar) as new:
    assert set(old.namelist()) == set(new.namelist())
    changed = sorted(n for n in old.namelist() if old.read(n)!=new.read(n))
    print('Changed entries:', *changed, sep='\n')
    assert set(changed)=={'com/mcsquad/ui/Theme.class','com/mcsquad/ui/Theme$1.class',
        'com/mcsquad/ui/client/ArtDirection.class','META-INF/neoforge.mods.toml'}
