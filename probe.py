import subprocess,zipfile,difflib,re,os
V=('26.1.2','26.4.1')
cp={v:f'jars/mc-{v}.jar:jars/fapi-{v}.jar:jars/fcap-{v}.jar' for v in V}
idx={v:set(n[:-6] for j in cp[v].split(':') for n in zipfile.ZipFile(j).namelist() if n.endswith('.class')) for v in V}
def javap(v,cs,fl=('-p',)):
    out={}
    cs=[c for c in cs if c in idx[v]]
    for i in range(0,len(cs),300):
        t=subprocess.run(['javap',*fl,'-cp',cp[v],*[c.replace('/','.') for c in cs[i:i+300]]],capture_output=True,text=True).stdout
        cur=None
        for l in t.split('\n'):
            m=re.match(r'^(?:[\w ]*?)(?:class|interface|enum|record) ([\w.$]+)',l)
            if m and l.rstrip().endswith('{'): cur=m[1].replace('.','/'); out[cur]=[]
            if cur is not None: out[cur].append(l)
    return out
if os.path.exists('classes.txt'):
    cs=[l.strip() for l in open('classes.txt') if l.strip()]
    names={v:{} for v in V}
    for c in idx['26.4.1']: names['26.4.1'].setdefault(c.split('/')[-1],[]).append(c)
    a,b=javap(V[0],cs),javap(V[1],cs)
    for c in cs:
        if c in idx[V[0]] and c not in idx[V[1]]: print('GONE',c,'->',names['26.4.1'].get(c.split('/')[-1]))
        elif c in a and c in b and a[c]!=b[c]:
            print('==',c)
            for l in difflib.unified_diff(sorted(a[c]),sorted(b[c]),n=0,lineterm=''):
                if l[0] in '+-' and not l.startswith(('+++','---')) and not re.search(r'lambda\$|\$VALUES|\$assertions',l): print(l[0],l[1:].strip().replace('java.util.','').replace('java.lang.',''))
if os.path.exists('request.txt'):
    for l in open('request.txt'):
        l=l.strip()
        if not l: continue
        k=l.split(); print('\n#### '+l)
        if k[0]=='schema':
            subprocess.run('git fetch -q --depth 1 origin port/26.4.1-fabric && git worktree add -f mod FETCH_HEAD >/dev/null 2>&1',shell=True)
            r=subprocess.run(['python3','schema.py',*k[1:]],capture_output=True,text=True); print(r.stdout[:60000],r.stderr[-1500:]); continue
        if k[0]=='data':
            print(zipfile.ZipFile('jars/mc-26.4.1.jar').read(k[1]).decode()[:1500]); continue
        if k[0]=='find':
            print('\n'.join(sorted(c for c in idx['26.4.1'] if re.search(k[1],c)))[:6000]); continue
        v=V[0] if k[0].endswith('old') else V[1]
        r=subprocess.run(['javap','-p',*(['-c','-constants'] if k[0].startswith('code') else []),'-cp',cp[v],k[1].replace('/','.')],capture_output=True,text=True); t=r.stdout or r.stderr
        if len(k)>2:
            if k[0].startswith('code'): t='\n\n'.join(x for x in t.split('\n\n') if re.search(k[2],x.strip('\n').split('\n')[0] if not x.startswith('Compiled') else '\n'.join(x.split('\n')[:4])))
            else: t='\n'.join(x for x in t.split('\n') if re.search(k[2],x))
        t=re.sub(r'^\s+\d+: (\w+)\s+(?:#\d+(?:,\s*\d+)?\s+// |)',r'   \1 ',t,flags=re.M)
        print(t[:14000])
