"""Check release identity and the dedicated server stock trace, from project root."""
from pathlib import Path
import hashlib
import xml.etree.ElementTree as ET

release = '0.3.0-alpha.4'
jar = f'mcsquad-ui-{release}.jar'
dist = Path('maven/com/mcsquad/mcsquad-ui') / release
payload = (Path('artifacts')/jar).read_bytes()
assert payload == (dist/jar).read_bytes()
digest = hashlib.sha256(payload).hexdigest()
assert digest == (dist/(jar+'.sha256')).read_text().strip()
print(jar, digest)
results = [ET.parse(p).getroot() for p in Path('build/test-results/test').glob('TEST-*.xml')]
assert sum(int(s.get('tests')) for s in results) >= 59
assert all(int(s.get(k)) == 0 for s in results for k in ('errors','failures','skipped'))
trace = (Path(__file__).parent/'stock.txt').read_text().splitlines()
assert len(trace) >= 5
for line in trace:
    fields = line.split()
    assert sum(int(fields[i]) for i in (1,2,3,4,6,7)) == 32
assert trace[1] == trace[3] and trace[1] != trace[2]
assert trace[0] == trace[-1]
print('JUnit, stock and Maven OK')
