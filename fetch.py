import json,os,urllib.request,zipfile,io
os.makedirs('jars',exist_ok=True)
def get(u): return urllib.request.urlopen(u).read()
man=None
for v in ('26.1.2','26.4.1'):
    p=f'jars/mc-{v}.jar'
    if os.path.exists(p): continue
    man=man or json.loads(get('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
    e=next(x for x in man['versions'] if x['id']==v)
    open(p,'wb').write(get(json.loads(get(e['url']))['downloads']['client']['url']))
for v in ('0.155.2+26.1.2','0.170.0+26.4.1'):
    p='jars/fapi-'+v.split('+')[1]+'.jar'
    if os.path.exists(p): continue
    z=zipfile.ZipFile(io.BytesIO(get(f'https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{v}/fabric-api-{v}.jar')))
    with zipfile.ZipFile(p,'w') as o:
        seen=set()
        for n in z.namelist():
            if n.startswith('META-INF/jars/') and n.endswith('.jar'):
                y=zipfile.ZipFile(io.BytesIO(z.read(n)))
                for m in y.namelist():
                    if m.endswith('.class') and m not in seen: seen.add(m); o.writestr(m,y.read(m))

for v,o in (('26.1.5','26.1.2'),('26.4.4','26.4.1')):
    p=f'jars/fcap-{o}.jar'
    if not os.path.exists(p): open(p,'wb').write(get(f'https://raw.githubusercontent.com/Fuzss/modresources/main/maven/fuzs/forgeconfigapiport/forgeconfigapiport-fabric/{v}/forgeconfigapiport-fabric-{v}.jar'))
