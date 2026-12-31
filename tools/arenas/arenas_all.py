"""Registry of every challenge arena: id -> builder returning (Vox, meta)."""
ARENAS = {}

def arena(aid):
    def deco(fn):
        ARENAS[aid] = fn
        return fn
    return deco

import arena_naruto  # noqa: E402,F401
import arena_db  # noqa: E402,F401
import arena_bleach  # noqa: E402,F401
import arena_jujutsu  # noqa: E402,F401
import arena_novos  # noqa: E402,F401
import arena_viloes  # noqa: E402,F401
import arena_gilgamesh  # noqa: E402,F401
import arena_jinwoo  # noqa: E402
import arena_onigashima  # noqa: E402
import arena_castelo  # noqa: E402
import arena_cemiterio  # noqa: E402
import arena_lugares  # noqa: E402
import arena_esferas  # noqa: E402
import arena_seireitei  # noqa: E402
import arena_shinobi  # noqa: E402
import arena_feiticeiros  # noqa: E402

# Of the three places drawn for the Jinwoo (jinwoo.py) Stark picked Beru's cave (2026-12-25)
ARENAS['jinwoo'] = lambda: arena_jinwoo.caverna()[:2]
# Stark 2026-12-29: the first Onigashima (a castle roof) was unbearable to fight on
ARENAS['joy_boy'] = arena_onigashima.onigashima
# Stark 2026-12-30: Kokushibo's room as the manga draws it; the first castle was a small hall over a 95 block drop
ARENAS['kokushibo'] = arena_castelo.castelo
ARENAS['makima'] = arena_cemiterio.cemiterio
# Stark 2026-12-30: every arena is the very place of the story, larger; Gojo, Sukuna, Bills, Madara and Saitama
ARENAS.update(arena_lugares.LUGARES)
# The six Dragon Ball souls, each in the place of its scene in the anime
ARENAS.update(arena_esferas.ESFERAS)
# Byakuya on Sokyoku Hill and Rukia in the city her Bankai froze (Stark 2026-12-31: "aprovadíssimas")
ARENAS.update(arena_seireitei.BLEACH)
# The six Naruto souls, each in the place of its scene
ARENAS.update(arena_shinobi.SHINOBI)
# The playable introduction still happens in the first Shibuya crossing and metro (ChallengeArenas.INTRO_ACTS)
ARENAS['intro_shibuya'], ARENAS['intro_metro'] = ARENAS['itadori'], ARENAS['choso']
# The seven Jujutsu souls, each in the place of its scene, larger
ARENAS.update(arena_feiticeiros.FEITICEIROS)
