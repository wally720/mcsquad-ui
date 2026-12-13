"""Run with Python 3.11+ from any directory. No optional packages."""
from collections import defaultdict
from itertools import groupby
from pathlib import Path
from statistics import median
from math import ceil
import csv

root = Path(__file__).resolve().parents[1] / 'metrics'
with (root / 'comparison.csv').open('w') as out:
    writer = csv.writer(out, lineterminator='\n')
    writer.writerow(['version','scenario','metric','n','median','p95'])
    for version in ('alpha','beta'):
        with (root / (version+'.csv')).open() as f:
            groups = [(k,list(g)) for k,g in groupby(csv.DictReader(f),key=lambda r:r['scenario'])]
        assert [k for k,_ in groups] == ['static','animated','hud','static','animated']
        data = dict(zip(('static','animated','hud','mixed'),(groups[i][1] for i in (0,1,2,4))))
        for scene in ('disabled','idle','static','animated','hud','mixed'):
            lines = (root / f'{version}-{scene}.txt').read_text().splitlines()
            probes = defaultdict(list)
            for line in lines:
                key,num = line.split()
                probes[key].append(int(num))
            def record(name,values,div=1):
                sample = sorted(v/div for v in values[4:36])
                assert len(sample)==32, (scene,name,len(sample))
                writer.writerow([version,scene,name,len(sample),round(median(sample),5),
                                 round(sample[ceil(.95*len(sample))-1],5)])
            times = probes['QA_runTick']
            record('frame_ms',[b-a for a,b in zip(times,times[1:])],1e6)
            record('heap_MiB',probes['QA_heap'],2**20)
            for key in ('QA_compose','QA_draw'):
                if key in probes:
                    record(key[3:]+'_ms',probes[key],1e6)
            if scene in data:
                records = data[scene][8:]
                for key,unit,div in [('raster_ns','raster_ms',1e6),('copy_ns','copy_ms',1e6),
                                     ('submit_ns','submit_ms',1e6),('bytes','upload_B',1),
                                     ('surfaces','surfaces',1),('native_pixel_bytes','native_KiB',1024)]:
                    record(unit,[int(r[key]) for r in records],div)
