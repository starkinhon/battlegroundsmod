import json,struct,numpy as np,zlib,sys
out=[];tv=ti=0
def smooth(P,N):
    k=np.round(P*400).astype(np.int64); _,inv=np.unique(k,axis=0,return_inverse=True); inv=inv.ravel()
    S=np.zeros((inv.max()+1,3)); np.add.at(S,inv,N); S/=np.maximum(np.linalg.norm(S,axis=1,keepdims=True),1e-6); return S[inv]
objs=[]
for f in ['light','hi0','hi7','hi14','misc','prim','vim']: objs+=json.load(open(f'out/{f}.json'))
# mirror frame into one mesh
mir=[o for o in objs if o['name'].startswith('mir')]; objs=[o for o in objs if not o['name'].startswith('mir')]
M=dict(name='mirror',L=0,y0=0,p=[],n=[],c=[],m=[],uv=None,ix=[],**{'def':[1,1,1,0,.3,0]})
for o in mir:
    b=len(M['p'])//3; M['p']+=o['p'];M['n']+=o['n'];M['ix']+=[i+b for i in o['ix']]
    d=o['def']; n=len(o['p'])//3; M['c']+=d[:3]*n; M['m']+=d[3:]*n
objs.append(M)
for o in objs:
    P=np.array(o['p'],float).reshape(-1,3);N=np.array(o['n'],float).reshape(-1,3);n=len(P)
    name=o['name']
    if name in('jet0','jet1') : pass
    C=np.array(o['c'],float).reshape(-1,3) if o['c'] else np.tile(np.array(o['def'][:3],float),(n,1))
    K=np.array(o['m'],float).reshape(-1,3)[:,2] if o['m'] else np.full(n,float(o['def'][5]))
    if name=='link': C[:]=[.85,.87,.9];K[:]=4
    col=np.concatenate([np.clip(np.round(np.clip(C,0,1)*255),0,255),K.reshape(-1,1)*10],1).astype(np.uint8)
    UV=np.array(o['uv'],float).reshape(-1,2) if o['uv'] else None
    S=smooth(P,N) if UV is None else N
    lo=P.min(0);hi=P.max(0);e=np.maximum((hi-lo).max(),1e-6)
    q=np.round((P-lo)/e*65535).astype(np.uint16)
    n8=lambda v:np.round(np.clip(v,-1,1)*127).astype(np.int8)
    cols=[q.view(np.uint8).reshape(n,6),n8(N).view(np.uint8),col,n8(S).view(np.uint8)]
    if UV is not None: cols.append(np.round((UV+4)/8*65535).astype(np.uint16).view(np.uint8).reshape(n,4))
    A=np.concatenate(cols,1); I=np.array(o['ix'])
    A,inv=np.unique(A,axis=0,return_inverse=True); inv=inv.ravel(); I=inv[I]
    T=I.reshape(-1,3); T=T[(T[:,0]!=T[:,1])&(T[:,1]!=T[:,2])&(T[:,0]!=T[:,2])]
    # reorder vertices by first use
    f=T.ravel(); u,first=np.unique(f,return_index=True); order=u[np.argsort(first)]; rm=np.zeros(len(A),int); rm[order]=np.arange(len(order)); A=A[order]; f=rm[f]
    n=len(A); tv+=n; ti+=len(f)//3
    nb=name.encode(); d=np.diff(f,prepend=0); z=np.where(d>=0,d*2,-d*2-1).astype(np.uint32)
    vb=bytearray()
    for x in z:
        x=int(x)
        while x>127: vb.append(x&127|128); x>>=7
        vb.append(x)
    out.append(struct.pack('>B',len(nb))+nb+struct.pack('>fffffffiiiB',o['L'] or 0,o['y0'] or 0,*lo,e,0,n,len(f),len(vb),1 if UV is not None else 0)+A.T.tobytes()+bytes(vb))
b=struct.pack('>i',len(out))+b''.join(out)
z=zlib.compress(b,9); print(len(objs),tv,ti,len(b),len(z)); open('malhas.bin','wb').write(b)
