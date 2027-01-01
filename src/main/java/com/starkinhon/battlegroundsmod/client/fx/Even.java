package com.starkinhon.battlegroundsmod.client.fx;

import net.minecraft.util.Mth;

// The low sheets of mist, sand and haze lie on a grid of ground heights. Where the ground drops (a wall, the rim of a pit, the mouth of a cave)
// a sheet stood upright like a pane of glass: there it fades out.
final class Even {
    private Even() {
    }

    // 1 on even ground, 0 beside a drop of 4 blocks or more. NaN is a spot with no ground.
    static float at(float[][] ground, int i, int j) {
        float most = 0;
        for (int a = Math.max(0, i - 1); a <= Math.min(ground.length - 1, i + 1); a++) {
            for (int b = Math.max(0, j - 1); b <= Math.min(ground[a].length - 1, j + 1); b++) {
                float d = Math.abs(ground[a][b] - ground[i][j]);
                if (d > most) {
                    most = d;
                }
            }
        }
        return Mth.clamp((4 - most) / 2, 0, 1);
    }
}
