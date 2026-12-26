# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Desenha as poses com nome no Blender (Cycles, CPU, ~10 s cada). Precisa de pip install bpy.
#   python folha_blender.py [indices]
import bpy, json, sys, os, math
from mathutils import Matrix, Quaternion, Vector
D=os.path.dirname(os.path.abspath(__file__)); poses=json.load(open(D+'/poses.json')); lam=json.load(open(D+'/lam.json'))
bpy.ops.wm.read_factory_settings(use_empty=True); sc=bpy.context.scene
C=Matrix(((1,0,0,0),(0,0,-1,0),(0,1,0,0),(0,0,0,1)))  # y pra cima -> z pra cima
def mat(name,img=None,cor=(.8,.8,.8,1),rough=.8):
    m=bpy.data.materials.new(name); m.use_nodes=True; nt=m.node_tree; b=next(n for n in nt.nodes if n.type=='BSDF_PRINCIPLED'); b.inputs['Roughness'].default_value=rough; b.inputs['Base Color'].default_value=cor
    if img:
        t=nt.nodes.new('ShaderNodeTexImage'); t.image=bpy.data.images.load(img); t.interpolation='Closest'
        nt.links.new(t.outputs['Color'],b.inputs['Base Color']); nt.links.new(t.outputs['Alpha'],b.inputs['Alpha'])
    return m
def mesh(name,V,F,UV,m):
    me=bpy.data.meshes.new(name); me.from_pydata(V,[],F); me.materials.append(m)
    if UV:
        l=me.uv_layers.new()
        for i,u in enumerate(UV): l.data[i].uv=u
    o=bpy.data.objects.new(name,me); sc.collection.objects.link(o); return o
def caixa(name,a,g,m):
    x,y,z,w,h,d,u,v=a; x0,x1,y0,y1,z0,z1=x-g,x+w+g,y-g,y+h+g,z-g,z+d+g; V=[];F=[];U=[]
    def q(c,a,b,e,f):
        k=len(V); V.extend((p[0],-p[1],-p[2]) for p in c); F.append((k,k+1,k+2,k+3)); U.extend((s/64,1-t/64) for s,t in((a,b),(e,b),(e,f),(a,f)))
    q([(x0,y0,z0),(x1,y0,z0),(x1,y1,z0),(x0,y1,z0)],u+d,v+d,u+d+w,v+d+h)
    q([(x1,y0,z1),(x0,y0,z1),(x0,y1,z1),(x1,y1,z1)],u+2*d+w,v+d,u+2*d+2*w,v+d+h)
    q([(x0,y0,z1),(x0,y0,z0),(x0,y1,z0),(x0,y1,z1)],u,v+d,u+d,v+d+h)
    q([(x1,y0,z0),(x1,y0,z1),(x1,y1,z1),(x1,y1,z0)],u+d+w,v+d,u+2*d+w,v+d+h)
    q([(x0,y0,z1),(x1,y0,z1),(x1,y0,z0),(x0,y0,z0)],u+d,v,u+d+w,v+d)
    q([(x0,y1,z0),(x1,y1,z0),(x1,y1,z1),(x0,y1,z1)],u+d+w,v+d,u+d+2*w,v)
    return mesh(name,V,F,U,m)
def caixas(w): return dict(head=[(-4,-8,-4,8,8,8,0,0),(-4,-8,-4,8,8,8,32,0)],body=[(-4,0,-2,8,12,4,16,16),(-4,0,-2,8,12,4,16,32)],armR=[(1-w,-2,-2,w,12,4,40,16),(1-w,-2,-2,w,12,4,40,32)],armL=[(-1,-2,-2,w,12,4,32,48),(-1,-2,-2,w,12,4,48,48)],legR=[(-2,0,-2,4,12,4,0,16),(-2,0,-2,4,12,4,0,32)],legL=[(-2,0,-2,4,12,4,16,48),(-2,0,-2,4,12,4,0,48)])
skin=mat('skin',D+'/skin.png'); alvo=mat('alvo',cor=(.42,.27,.13,1)); lm=mat('lam',D+'/lamTex.png',rough=.6)
N={k:[caixa('n_'+k,a,(.5 if k=='head' else .25)*i,skin) for i,a in enumerate(v)] for k,v in caixas(3).items()}
A={k:[caixa('a_'+k,v[0],0,alvo)] for k,v in caixas(4).items()}
n=len(lam)//8; N['blade']=[mesh('lam',[(lam[i*8]*16/.9375+3,lam[i*8+1]*17,lam[i*8+2]*17) for i in range(n)],[(i,i+1,i+2) for i in range(0,n,3)],[(lam[i*8+3],1-lam[i*8+4]) for i in range(n)],lm)]
def poe(G,p):
    for k,os_ in G.items():
        v=p[k]; M=C@Matrix.Translation(v[:3])@Quaternion((v[6],v[3],v[4],v[5])).to_matrix().to_4x4()
        for o in os_: o.matrix_world=M
# chão de blocos, fundo amarelo da gravata dele
ch=mat('chao',cor=(.50,.53,.56,1),rough=.95); mesh('chao',[(-900,-900,0),(900,-900,0),(900,900,0),(-900,900,0)],[(0,1,2,3)],None,ch)
w=bpy.data.worlds.new('w'); sc.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(.80,.86,.92,1); w.node_tree.nodes['Background'].inputs[1].default_value=.7
def luz(e,size,cor): 
    l=bpy.data.lights.new('l','AREA'); l.energy=e; l.size=size; l.color=cor; o=bpy.data.objects.new('l',l); sc.collection.objects.link(o); return o
key=luz(62000,18,(1,.95,.86)); rim=luz(40000,14,(.7,.85,1))
cam=bpy.data.objects.new('c',bpy.data.cameras.new('c')); sc.collection.objects.link(cam); sc.camera=cam; cam.data.lens=51; cam.data.clip_end=4000
def olha(o,p,t): o.location=p; o.rotation_euler=(Vector(t)-Vector(p)).to_track_quat('-Z','Y').to_euler()
sc.render.engine='CYCLES'; sc.cycles.samples=40; sc.cycles.use_denoising=True; sc.cycles.max_bounces=4; sc.render.resolution_x=720; sc.render.resolution_y=600; sc.view_settings.view_transform='Standard'
os.makedirs(D+'/cel',exist_ok=True)
for i in ([int(x) for x in sys.argv[1:]] or range(len(poses))):
    p=poses[i]; poe(N,p['n']); poe(A,p['a']); z,y=p['z'],p['y']; f=Vector((0,-(z+7),max(16.5,y+5)))
    olha(cam,f+Vector((-86,-34,16)),f); olha(key,f+Vector((-60,-50,80)),f); olha(rim,f+Vector((40,70,60)),f)
    sc.render.filepath=D+'/cel/%02d.png'%(i+1); bpy.ops.render.render(write_still=True)
if len(sys.argv)==1: bpy.ops.wm.save_as_mainfile(filepath=D+'/folha.blend')
