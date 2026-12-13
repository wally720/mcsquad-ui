"""Run from repository root. No third-party libraries required."""
from pathlib import Path
import csv
from collections import defaultdict
from statistics import median
from math import ceil

folder = Path(__file__).resolve().parents[1] / "metrics"


def dist(data):
    return round(median(data), 4), round(sorted(data)[ceil(.95*len(data))-1], 4)


metrics = dict(interval_ns=1e6, raster_ns=1e6, copy_ns=1e6, submit_ns=1e6,
               bytes=1, jvm_heap=1048576, native_pixel_bytes=1024)
writer = csv.writer(__import__('sys').stdout, lineterminator='\n')
writer.writerow(['trial','metric','n','median','p95'])
groups = defaultdict(list)
for path in sorted(folder.glob('a?-*.csv')):
    with path.open() as f:
        rows = [r for r in csv.DictReader(f) if r['scenario']=='animated']
    assert len(rows) >= 70, (path,len(rows))
    rows = rows[20:70]
    for key, divisor in metrics.items():
        vals = [int(r[key])/divisor for r in rows]
        writer.writerow([path.stem,key,len(vals),*dist(vals)])
        groups[path.stem[:2],key].extend(vals)
    probes = defaultdict(list)
    for line in path.with_suffix('.txt').read_text().splitlines():
        name, ns = line.split()
        probes[name].append(int(ns)/1e6)
    for key, values in probes.items():
        # Timings are an independent steady-state sample, excluding the first and last calls.
        vals = values[-55:-5]
        assert len(vals)==50
        writer.writerow([path.stem,key,len(vals),*dist(vals)])
        groups[path.stem[:2],key].extend(vals)
for (version,key), values in sorted(groups.items()):
    writer.writerow([version,key,len(values),*dist(values)])
