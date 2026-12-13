"""Validation of stored evidence, no game or third-party dependencies."""
from pathlib import Path
from struct import unpack
import csv
import re
from xml.etree import ElementTree as ET

here = Path(__file__).resolve().parent
rows = (here/'inventory.txt').read_text().splitlines()
checks = [r for r in rows if 'minecraft:apple' in r]
assert len(checks) >= 10
for row in checks:
    stacks = re.findall(r'count: (\d+), Slot: \d+b, id: "minecraft:apple"', row)
    assert sum(map(int, stacks)) == 24, row
assert all('count: 1' in r for r in rows if 'diamond_chestplate' in r)
assert len([r for r in rows if 'Found 24 matching' in r]) >= 10
with (here/'metrics/client.csv').open() as f:
    data = list(csv.DictReader(f))
assert any(r['scenario']=='static' and int(r['bytes'])==0 for r in data)
assert any(r['scenario']=='animated' and 0<int(r['bytes'])<8294400 for r in data)
assert {r['scenario'] for r in data} == {'inventory','animated','static','viewport','monitor','hud'}
for size in ('960x720','1920x1080','2560x1440','3840x2160'):
    image = here/'screenshots'/(size+'.png')
    assert unpack('>II',image.read_bytes()[16:24]) == tuple(map(int,size.split('x')))
suites = ET.parse(here/'junit.xml').getroot()
assert sum(int(s.get('tests')) for s in suites) == 43
assert all(int(s.get(k)) == 0 for s in suites for k in ('skipped','errors','failures'))
assert (here/'cycles.txt').read_text().count('UI_CLOSE live=0') >= 61
print('OK',len(checks),'inventory snapshots,',len(data),'performance samples')
