"""Only what the mod loads, without the preview's mesh (build.py --mod does both and takes far longer):
  MC_ASSETS=<extracted client jar> python3 tools/arenas/exporta.py [arena ids...]"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import build, modexport
RES = os.path.dirname(os.path.abspath(__file__)) + '/../../src/main/resources'
for aid in sys.argv[1:]:
    v, m, log = build.make(aid); modexport.export(RES, aid, v, m); print(aid, len(v.b), 'blocks', 'lights, dark, loose, props', log, flush=True)
