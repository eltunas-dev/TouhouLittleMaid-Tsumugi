# Compares the JSON shapes of the mod's data with those of vanilla data of the same kind.
import json,zipfile,pathlib,collections,sys
Z=zipfile.ZipFile('jars/mc-26.4.1.jar')
DISC=('trigger','condition','function','type','model')
def kind(v): return 'obj' if isinstance(v,dict) else 'list' if isinstance(v,list) else 'bool' if isinstance(v,bool) else 'num' if isinstance(v,(int,float)) else 'str'
def walk(o,ctx,out,ex):
    if isinstance(o,list):
        for x in o: walk(x,ctx+'[]',out,ex)
    elif isinstance(o,dict):
        c=ctx
        for d in DISC:
            if isinstance(o.get(d),str) and (d!='model' or 'type' in o):
                v=o[d]; c=d+'='+(v if ':' in v else 'minecraft:'+v); break
        for k,v in o.items():
            kk='*' if ctx.endswith(('criteria','.key','textures','.minecraft:enchantments','variants','predicates','components')) and c==ctx else k
            out[c][(kk,kind(v))]+=1; ex.setdefault((c,kk,kind(v)),json.dumps(v)[:160])
            walk(v,c+'.'+kk,out,ex)
KINDS=['data/%s/'+k+'/' for k in ('advancement','loot_table','recipe','tags','enchantment','damage_type','painting_variant','timeline','worldgen')]+['assets/%s/items/','assets/%s/blockstates/','assets/%s/models/item/','assets/%s/models/block/']
van={k:(collections.defaultdict(collections.Counter),{}) for k in KINDS}
for n in Z.namelist():
    if n.endswith('.json'):
        for k in KINDS:
            if n.startswith(k%'minecraft'): walk(json.loads(Z.read(n)),k.split('/')[2],*van[k])
seen=set()
for root in ('mod/src/main/generated','mod/src/main/resources'):
    for p in sorted(pathlib.Path(root).rglob('*.json')):
        r=p.relative_to(root).parts
        if len(r)<4: continue
        for k in KINDS:
            q=k.split('/')
            if r[0]==q[0] and '/'.join(r[2:]).startswith('/'.join(q[2:])):
                out=collections.defaultdict(collections.Counter); walk(json.loads(p.read_text(encoding='utf-8')),q[2],out,ex:={})
                V,E=van[k]
                for c in out:
                    if c not in V:
                        if (k,c) not in seen: seen.add((k,c)); print('CTX?',k,c,sorted(x[0]+':'+x[1] for x in out[c]),'|',p.name)
                        continue
                    for key in out[c]:
                        if key not in V[c] and (k,c,key) not in seen:
                            seen.add((k,c,key)); print('KEY?',k,c,key[0]+':'+key[1],'=',ex[(c,)+key][:110],'|',p.name,'| vanilla:',sorted(x[0]+':'+x[1] for x in V[c])[:14])
if len(sys.argv)>1:
    print('======VANILLA')
    for k in ('data/%s/loot_table/','data/%s/advancement/'):
        V,E=van[k]
        for c in sorted(V):
            if any(w in c for w in ('survives','block_state_prop','entity_prop','enchant_rand','set_count','set_damage','set_comp','all_of','advancement_reward','trigger=minecraft:player_killed_entity','thrown_item','item_modifier','sequence')): print(k[7:12],c,{x[0]+':'+x[1]:E[(c,)+x][:130] for x in V[c]})
