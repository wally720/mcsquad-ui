from pathlib import Path
from hashlib import sha256
from zipfile import ZipFile
from xml.etree import ElementTree
import csv

version = '1.0.0-beta.1'
jar = 'mcsquad-ui-' + version + '.jar'
dist = Path('maven/com/mcsquad/mcsquad-ui') / version
root = Path(__file__).resolve().parents[1]
payload = (Path('artifacts')/jar).read_bytes()
digest = sha256(payload).hexdigest()
assert payload == (dist/jar).read_bytes()
for extension in ('jar', 'module', 'pom'):
    file = dist/('mcsquad-ui-' + version + '.' + extension)
    assert sha256(file.read_bytes()).hexdigest() == Path(str(file)+'.sha256').read_text().strip()
with ZipFile(Path('artifacts')/jar) as z:
    assert z.testzip() is None
    assert version in z.read('META-INF/neoforge.mods.toml').decode()
    assert all('META-INF/licenses/'+n in z.namelist() for n in ('GUST-FONT-LICENSE.TXT','LICENSE.txt'))
    assert not any(n.startswith(('demo/', 'net/minecraft/', 'org/junit/', 'Probe')) for n in z.namelist())
results = [ElementTree.parse(p).getroot() for p in Path('build/test-results/test').glob('TEST-*.xml')]
assert sum(int(s.get('tests')) for s in results) >= 66
assert all(int(s.get(k)) == 0 for s in results for k in ('errors','failures','skipped'))
for i in range(1,10):
    assert (root/'screenshots'/f'{i:02}.png').read_bytes()[:8] == b'\x89PNG\r\n\x1a\n'
stock = [row.split() for row in (root/'metrics/stock.txt').read_text().splitlines()]
assert len(stock) >= 4
for row in stock:
    assert len(row) == 13
    assert sum(int(row[i]) for i in (1,2,3,4,6,7,10,11)) == 44
assert stock[1].count('true') == 2 and stock[2][4] == '0'
with (root/'metrics/comparison.csv').open() as f:
    data = list(csv.DictReader(f))
    assert all(int(r['n']) == 32 for r in data)
    assert len([r for r in data if r['metric']=='frame_ms']) == 12
print(jar, digest, 'OK')
