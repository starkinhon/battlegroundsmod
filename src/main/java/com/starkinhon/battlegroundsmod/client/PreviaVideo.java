// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.nio.file.Path;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import org.jcodec.api.FrameGrab;
import org.jcodec.api.PictureWithMetadata;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.io.SeekableByteChannel;
import org.jcodec.common.model.Picture;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

// Plays one H.264 file in a loop into a texture. JCodec (pure Java) decodes on its own thread, a few frames ahead; the
// render thread only copies the frame that is due. JCodec hands the frames in file order, so the videos have no B-frames.
public final class PreviaVideo {
    public static final int W = 640, H = 360;
    public static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "skill_preview");
    private static final int AHEAD = 5;

    // at: seconds since the start, already counting the loops
    private record Frame(NativeImage image, double at) {
    }

    private final Path path;
    private final BlockingQueue<NativeImage> free = new ArrayBlockingQueue<>(AHEAD);
    private final BlockingQueue<Frame> ready = new ArrayBlockingQueue<>(AHEAD);
    private final NativeImage[] images = new NativeImage[AHEAD];
    private final DynamicTexture texture = new DynamicTexture(W, H, false);
    private final Thread thread;
    private volatile boolean closed, failed;
    private long start = -1;
    private boolean shown;

    // Render thread.
    public PreviaVideo(Path path) {
        this.path = path;
        for (int i = 0; i < AHEAD; i++) {
            images[i] = new NativeImage(W, H, false);
            free.add(images[i]);
        }
        Minecraft.getInstance().getTextureManager().register(TEX, texture);
        thread = new Thread(this::decode, "Souls previa video");
        thread.setDaemon(true);
        thread.start();
    }

    public boolean failed() {
        return failed;
    }

    // Uploads the frame that is due; true when TEX has a picture.
    public boolean update() {
        long now = Util.getMillis();
        Frame due = null, next;
        while ((next = ready.peek()) != null && (start < 0 || next.at <= (now - start) / 1000.0)) {
            ready.poll();
            if (due != null) {
                free.add(due.image);
            }
            due = next;
            if (start < 0) {
                start = now - Math.round(next.at * 1000);
            }
        }
        if (due != null) {
            // decoding fell behind (slow PC): play slower instead of skipping forever
            if ((now - start) / 1000.0 - due.at > 0.25) {
                start = now - Math.round(due.at * 1000);
            }
            texture.bind();
            due.image.upload(0, 0, 0, false);
            free.add(due.image);
            shown = true;
        }
        return shown;
    }

    // Render thread. The images are only freed after the decoder is done with them.
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        thread.interrupt();
        Minecraft.getInstance().getTextureManager().release(TEX);
    }

    private void decode() {
        try {
            double loop = 0;
            while (!closed) {
                double end = loop;
                int frames = 0;
                try (SeekableByteChannel ch = NIOUtils.readableChannel(path.toFile())) {
                    FrameGrab grab = FrameGrab.createFrameGrab(ch);
                    PictureWithMetadata p;
                    while (!closed && (p = grab.getNativeFrameWithMetadata()) != null) {
                        NativeImage img = free.take();
                        paint(p.getPicture(), img);
                        ready.put(new Frame(img, loop + p.getTimestamp()));
                        end = loop + p.getTimestamp() + p.getDuration();
                        frames++;
                    }
                }
                if (frames == 0) {
                    throw new IllegalStateException("no frames");
                }
                loop = end + 0.4;
            }
        } catch (InterruptedException e) {
            // closed
        } catch (Exception | LinkageError e) {
            if (!closed) {
                BattlegroundsMod.LOGGER.warn("Preview {} does not play", path.getFileName(), e);
                failed = true;
            }
        } finally {
            while (!closed) {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    break;
                }
            }
            // back on the render thread: nothing uploads these any more once closed
            Minecraft.getInstance().execute(() -> {
                for (NativeImage i : images) {
                    i.close();
                }
            });
        }
    }

    // YUV 4:2:0 (BT.601, limited range; JCodec keeps the samples minus 128) to the texture's ABGR.
    private static void paint(Picture p, NativeImage img) {
        byte[] py = p.getPlaneData(0), pu = p.getPlaneData(1), pv = p.getPlaneData(2);
        int sy = p.getPlaneWidth(0), sc = p.getPlaneWidth(1);
        if (p.getWidth() < W || p.getHeight() < H) {
            throw new IllegalStateException("size " + p.getWidth() + "x" + p.getHeight());
        }
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int l = 298 * (py[y * sy + x] + 112), c = (y >> 1) * sc + (x >> 1), u = pu[c], v = pv[c];
                int r = clamp(l + 409 * v + 128 >> 8), g = clamp(l - 100 * u - 208 * v + 128 >> 8), b = clamp(l + 516 * u + 128 >> 8);
                img.setPixelRGBA(x, y, 0xFF000000 | b << 16 | g << 8 | r);
            }
        }
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }
}
