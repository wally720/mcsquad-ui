"""Replay checks on the recorded Minecraft client samples. Python 3, standard library."""
from csv import DictReader
from pathlib import Path
from statistics import median
from struct import unpack

here = Path(__file__).resolve().parent

def samples(name):
    with (here / (name + '.csv')).open() as stream:
        return [dict((k, int(v)) for k, v in r.items()) for r in DictReader(stream)]

before, after, stress = map(samples, ['a1', 'a2', 'gui4'])
for group in [before, after]:
    steady = group[20:100]
    assert len(steady) == 80
    for key in list(steady[0])[1:]:
        values = sorted(row[key] for row in steady)
        print(key, 'median', median(values), 'p95', values[75])
    print()
assert all(r['bytes'] == 1920*1080*4 for r in before[20:100])
assert all(r['bytes'] == (70*3)**2*4 for r in after[20:100])
assert all(r['rasters'] == r['invalidations'] == r['bytes'] == 0 for r in after[147:196])
execution = (here / 'execution.txt').read_text()
# R08. F3+T after sample 224. Rebuild the five layers once, then only the crest.
assert 'UI_RELOAD 2' in execution
assert after[224]['rasters'] == 5 and after[224]['bytes'] == after[0]['bytes']
assert after[225]['rasters'] == 1 and after[225]['live'] == 5
for size in ['1920x1080', '2560x1440', '3840x2160', '960x720', 'moderna-gui4']:
    with (here / 'screenshots' / (size+'.png')).open('rb') as image:
        assert unpack('>II', image.read(24)[16:]) == tuple(map(int, ('1920x1080' if size=='moderna-gui4' else size).split('x')))
assert stress[7]['bytes'] == (70*4)**2*4
assert execution.split('[gui4]')[1].count('UI_CLOSE live=0') == 61
assert 'BUILD SUCCESSFUL' in execution
print('OK')
