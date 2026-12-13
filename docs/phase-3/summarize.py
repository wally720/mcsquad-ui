"""Summarize Studio CSV, without third party dependencies."""
import csv
import math
import statistics
import sys
from collections import defaultdict

groups = defaultdict(list)
with open(sys.argv[1], encoding="utf-8") as source:
    for row in csv.DictReader(source):
        groups[row.pop("scenario")].append({k: int(v) for k, v in row.items()})
required = {"hud", "inventory", "viewport", "animated", "static", "monitor"}
if required - groups.keys():
    raise SystemExit(f"Missing scenarios: {required - groups.keys()}")
print("scenario,n,fps,median_ms,p95_ms,raster_ms,submit_ms,bytes,invalidations,surfaces,jvm_mib,native_kib,gpu_est_kib,components")
for name, rows in sorted(groups.items()):
    def median(key, divisor=1):
        return round(statistics.median(r[key] for r in rows)/divisor, 3)
    frames = sorted(r["interval_ns"] for r in rows)
    print(name, len(rows), median("fps"), median("interval_ns", 1e6),
          round(frames[math.ceil(.95*len(rows))-1]/1e6, 3),
          median("raster_ns", 1e6), median("submit_ns", 1e6),
          median("bytes"), median("invalidations"), median("surfaces"),
          median("jvm_heap", 2**20), median("native_pixel_bytes", 1024),
          median("estimated_gpu_bytes", 1024), median("components"), sep=",")
