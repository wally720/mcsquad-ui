"""Run with python3 after the Gradle build, from the repository root."""
import csv
import hashlib
import xml.etree.ElementTree as ET
from pathlib import Path

base = Path(__file__).parent
tests = [ET.parse(p).getroot() for p in Path('build/test-results/test').glob('TEST-*.xml')]
assert sum(int(s.get('tests')) for s in tests) >= 49
assert all(int(s.get(k)) == 0 for s in tests for k in ('errors', 'failures', 'skipped'))

stock = [s.split() for s in (base/'metrics/stock.txt').read_text().splitlines()]
for row in stock:
    assert sum(int(row[i]) for i in [1, 2, 3, 4, *range(6, len(row), 4),
                                      *range(7, len(row), 4)]) == 44
assert stock[0] == stock[1] and stock[2][1:5] == ['8'] * 4
assert stock[3][4] == '0' and stock[3].count('true') == 2
assert stock[4][1:5] == stock[5][1:5] == stock[6][1:5] == ['28','8','8','0']
assert 'Test116' not in stock[5] and 'Test116' in stock[6]
with (base/'metrics/client.csv').open() as f:
    rows = list(csv.DictReader(f))
for scenario in ('animated', 'static'):
    values = [int(r['bytes']) for r in rows if r['scenario'] == scenario]
    if scenario == 'animated':
        assert values.count(0) >= 34
    else:
        # Includes typing, pointer changes and reopening the catalog.
        assert any(values[i:i+5] == [0]*5 for i in range(len(values)-4))
version = '0.3.0-alpha.2'
jar = f'mcsquad-ui-{version}.jar'
dist = Path('maven/com/mcsquad/mcsquad-ui') / version
payload = (dist/jar).read_bytes()
assert payload == (Path('artifacts')/jar).read_bytes()
assert hashlib.sha256(payload).hexdigest() == (dist/(jar+'.sha256')).read_text().strip()
print('JUnit, concurrent stock, transfers and Maven OK')
