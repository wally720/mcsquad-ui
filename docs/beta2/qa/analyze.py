"""Reproduce from raw/ with Python 3.11+. Each unit of comparison is a fresh JVM."""
import csv
import re
from pathlib import Path
from statistics import median
from math import ceil

root = Path(__file__).resolve().parents[1]
raw = root/'raw'
scenes = {'disabled':['control','alpha','beta','fix'], 'hud':['alpha','beta','fix'], 'mixed':['alpha','beta','fix']}
series = {}
summaries, peaks, contrasts = [], [], []

def p95(items):
    return sorted(items)[ceil(.95*len(items))-1]

def save(name, rows):
    with (root/name).open('w') as f:
        writer = csv.DictWriter(f,fieldnames=list(rows[0]),lineterminator='\n')
        writer.writeheader()
        writer.writerows(rows)

for scene, variants in scenes.items():
    for version in variants:
        for run in range(1,6):
            tag = dict(scene=scene,version=version,round=run)
            path = raw/f'{scene}-{version}-{run}.csv'
            with path.open() as f:
                rows = [{k:(float(v) if k=='load1' else int(v)) for k,v in row.items()} for row in csv.DictReader(f)]
            assert len(rows)==200, path
            mode = 'off' if scene=='disabled' else 'on'
            gc = (raw/f'gc-{mode}-{version}-{run}.log').read_text().splitlines()
            pauses = []
            for line in gc:
                end, duration = re.match(r'\[(\d+)ms\].* (\d+(?:\.\d+)?)ms$',line).groups()
                pauses.append((int(end)-float(duration),int(end)))
            prev = None
            for row in rows:
                end = row['uptime_ms']
                start = prev if prev is not None else end-row['frame_ns']/1e6
                assert end>start and row['frame_ns']>0
                assert (row['draw_ns']>0)==(scene!='disabled')
                assert (row['compose_ns']>0)==(scene=='mixed')
                assert row['upload_B']>=0 and row['render_alloc_B']>0
                row['gc_overlap_ms']=round(sum(max(0,min(end,b)-max(start,a)) for a,b in pauses),4)
                prev=end
            series[scene,version,run] = rows
            for key in rows[0]:
                if key=='uptime_ms':continue
                values = [r[key] for r in rows]
                summaries.append(dict(**tag,metric=key,n=len(values),median=median(values),
                                      p95=p95(values),maximum=max(values),total=round(sum(values),4)))
            if scene!='disabled':
                for row in sorted(rows,key=lambda r:r['draw_ns'],reverse=True)[:10]:
                    peaks.append(dict(**tag,**row))
save('series.csv',summaries)
save('peaks.csv',peaks)

def q(scene,v,k,stat):
    return [s[stat] for s in summaries if s['scene']==scene and s['version']==v and s['metric']==k]

lines = ['# Resultados por escenario','',
         'Cada celda muestra la mediana de cinco medianas y la mediana de cinco p95. Tiempos en ms y asignaciones y envíos en bytes. [Series](series.csv) · [Diferencias por ronda](pairs.csv) · [Picos de Hud.draw](peaks.csv).','']
for scene,variants in scenes.items():
    lines += ['## '+scene,'','| Métrica | '+' | '.join(variants)+' |','|---|'+'---:|'*len(variants)]
    for key in list(series[scene,variants[0],1][0])[1:]:
        divisor = 1e6 if key.endswith('_ns') else 1
        metric = key.replace('_ns','_ms')
        cells=[]
        for v in variants:
            values=[median(q(scene,v,key,stat))/divisor for stat in ['median','p95']]
            cells.append(' / '.join(f'{x:.5f}'.rstrip('0').rstrip('.') for x in values))
        lines.append('| '+metric+' | '+' | '.join(cells)+' |')
    lines += ['','P95 de cuadro por ronda, en ms','','| Perfil | 1 | 2 | 3 | 4 | 5 |','|---|---:|---:|---:|---:|---:|']
    for v in variants:
        lines.append('| '+v+' | '+' | '.join(f'{x/1e6:.2f}' for x in q(scene,v,'frame_ns','p95'))+' |')
    lines.append('')
    for i,a in enumerate(variants):
        for b in variants[i+1:]:
            for k in ('frame_ns','draw_ns','draw_cpu_ns','compose_ns','raster_ns','submit_ns','render_alloc_B'):
                x,y=[q(scene,v,k,'p95') for v in [a,b]]
                if min(x)==0:continue
                ds=[round(100*(j/i-1),3) for i,j in zip(x,y)]
                contrasts.append(dict(scene=scene,base=a,candidate=b,metric=k,
                    **{f'round{n+1}_pct':d for n,d in enumerate(ds)},median_pct=median(ds),
                    increased=sum(d>0 for d in ds)))
save('pairs.csv',contrasts)
(root/'RESULTS.md').write_text('\n'.join(lines))
print(len(series),sum(map(len,series.values())))

# Keep absolute spikes distinct from relative tail ranks. A single sample can meet several conditions.
tails=[]
for scene in ('hud','mixed'):
    for version in scenes[scene]:
        rows=[r for (s,v,_),group in series.items() if s==scene and v==version for r in group]
        high=[r for r in rows if r['draw_ns']>=2_000_000]
        slow=[r for (s,v,_),group in series.items() if s==scene and v==version
              for r in sorted(group,key=lambda x:x['frame_ns'])[-10:]]
        for subset,data in [('all',rows),('draw_2ms',high),('frame_top10_per_round',slow)]:
            tails.append(dict(scene=scene,version=version,subset=subset,n=len(data),
                gc_frames=sum(r['gc_overlap_ms']>0 for r in data),
                draw_2ms=sum(r['draw_ns']>=2_000_000 for r in data),
                cpu_below_half=sum(2*r['draw_cpu_ns']<r['draw_ns'] for r in data),
                raster_above_half=sum(2*r['raster_ns']>r['draw_ns'] for r in data),
                submit_above_half=sum(2*r['submit_ns']>r['draw_ns'] for r in data),
                max_draw_ns=max((r['draw_ns'] for r in data),default=''),
                max_upload_B=max((r['upload_B'] for r in data),default='')))
save('tails.csv',tails)

# Sensitivity of the previous sample size. Overlapping windows are not independent runs.
windows=[]
for (scene,version,run),rows in series.items():
    for metric in ('frame_ns','draw_ns'):
        if metric=='draw_ns' and scene=='disabled':
            continue
        data=[r[metric] for r in rows]
        values=[p95(data[start:start+32]) for start in range(len(data)-31)]
        windows.append(dict(scene=scene,version=version,round=run,metric=metric,
            min32=min(values),median32=median(values),max32=max(values),p95_200=p95(data)))
save('windows.csv',windows)
