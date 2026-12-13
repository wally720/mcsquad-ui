package com.mcsquad.ui.client;

import static com.mcsquad.ui.Art.*;
import static com.mcsquad.ui.Node.*;
import static com.mcsquad.ui.Node.Anchor.*;

import com.mcsquad.ui.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

final class StudioScreen extends ArtScreen {
    static final String[] modules = {
        "Componentes",
        "Gráficos",
        "Tipografía",
        "Animación",
        "Temas",
        "Inventario",
        "Visor 3D",
        "HUD",
        "Rendimiento"
    };
    static final String[] snippets = {
        "",
        "Art.mask(image, Art.circle(64, 64, 60))",
        "a.type(box, text, type, theme.ink())",
        "node.transform(new Pose(dx, 0, 1, radians))",
        "button(\"Ver\", action).paint(renderer)",
        "new NativeMenuScreen<>(menu, inv, title, w, h, theme, slots)",
        "new Viewport(box, zoom, yaw, 0, 0).entity(g, player)",
        "hud.draw(graphics, Theme.night())",
        "profiler.export(Path.of(\"studio.csv\"))"
    };
    static final String[] fonts = {"dejavusans.ttf", "lmroman10-regular.otf", "dejavusansmono.ttf"};
    static final int mint = 0xff69efd0, white = 0xffeff2ff, lilac = 0xffb497ff, muted = 0xffa1accb;
    private int page, index, clicks, faceId, alignment = 1, curve, model, skin;
    private double amount = .63, tracking = .02, phase;
    private boolean bright = true,
            active = true,
            bold,
            disabled,
            selected,
            glow = true,
            texture = true;
    private long last, frameId;
    private final Node body = column(6),
            side = column(4),
            search = textField("Buscar…", this::find);
    private Node preview, inspect, demo, help, notice, shift, stage;
    private final BufferedImage[] icons = new BufferedImage[3];
    private Entity subject;
    private String result = "19 componentes";
    private double noticeTime;

    StudioScreen() {
        super(Component.literal("MCSquad UI Studio"), panel(), Theme.night());
        for (int i = 0; i < 3; i++) icons[i] = Insignia.icon(i, theme);
        root.paint(
                        (c, n, t) -> {
                            Art a = (Art) c;
                            Box b = n.bounds();
                            a.gradient(b, 0xff0d1122, 0xff161731);
                            a.paint(
                                    circle(0, 0, b.w() * .65),
                                    radial(0, 0, b.w() * .65f, 0xff21365a, 0x00142036));
                        })
                .padding(10);
        side.add(
                label("M  /  STUDIO")
                        .size(0, 21)
                        .paint(
                                (c, n, t) ->
                                        type((Art) c, n.bounds(), n.caption(), 12, mint, true)));
        side.add(search.size(0, 19));
        for (int i = 0; i < modules.length; i++) {
            int id = i;
            side.add(
                    button("0" + (i + 1) + "    " + modules[i], () -> open(id))
                            .paint(
                                    (c, n, t) -> {
                                        Box b = n.bounds();
                                        if (page == id || n.hovered() || n.focused())
                                            c.round(b, 5, page == id ? 0xff24424e : 0xff293354);
                                        if (page == id)
                                            c.round(
                                                    new Box(b.x(), b.y() + 3, 2, b.h() - 6),
                                                    1,
                                                    mint);
                                        type(
                                                (Art) c,
                                                b,
                                                n.caption(),
                                                8,
                                                page == id ? mint : white,
                                                page == id);
                                    }));
        }
        root.add(row(9, side, body));
        open(0);
    }

    @Override
    protected void init() {
        side.size(new Responsive(.17, 79, 138).resolve(width), 0);
        super.init();
        inspect.size(new Responsive(.21, 85, 180).resolve(width), 0);
    }

    @Override
    protected Theme current() {
        return theme.typography(
                theme.font(), (float) Math.clamp(width / 640., 1, 1.5), theme.ink());
    }

    private void type(Art a, Box b, String text, float size, int color, boolean emphasis) {
        var font = face(theme.font());
        a.type(
                b,
                text,
                new Type(
                        emphasis ? font.deriveFont(Font.BOLD) : font,
                        size * (float) Math.clamp(width / 640., 1, 1.55),
                        0,
                        1,
                        CENTER,
                        CENTER,
                        false,
                        true),
                color);
    }

    private void find(String term) {
        if (term.isBlank()) {
            result = "19 componentes";
            body.invalidate();
            return;
        }
        for (int i = 0; i < Catalog.names.length; i++)
            if (Catalog.names[i].toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT))) {
                result = "Coincidencia";
                index = i;
                open(0);
                return;
            }
        result = "Sin resultados";
        body.invalidate();
    }

    private void clear(Node n) {
        for (Node child : List.copyOf(n.children)) n.remove(child);
    }

    private void open(int id) {
        if (help != null) root.remove(help);
        if (notice != null) root.remove(notice);
        help = notice = demo = shift = null;
        subject = null;
        page = id;
        clear(body);
        preview =
                panel().padding(6)
                        .paint(
                                (c, n, t) -> {
                                    Art a = (Art) c;
                                    Box b = n.bounds();
                                    a.frame(b, 9, 0xff34405d, 0xff10182c);
                                    for (int y = b.y() + 12; y < b.bottom() - 5; y += 12)
                                        for (int x = b.x() + 12; x < b.right() - 5; x += 12)
                                            a.paint(circle(x, y, .56), rgba(0x445574a1));
                                });
        inspect =
                column(5)
                        .padding(7)
                        .size(new Responsive(.21, 85, 180).resolve(width), 0)
                        .paint((c, n, t) -> c.round(n.bounds(), 9, 0xff222b46));
        inspect.add(
                label("INSPECTOR")
                        .size(0, 12)
                        .paint(
                                (c, n, t) ->
                                        type((Art) c, n.bounds(), n.caption(), 8, lilac, true)));
        body.add(
                row(
                                5,
                                label(modules[id])
                                        .paint(
                                                (c, n, t) ->
                                                        type(
                                                                (Art) c,
                                                                n.bounds(),
                                                                n.caption(),
                                                                15,
                                                                white,
                                                                true)),
                                label("MCSQUAD    /    0.3").size(110, 0))
                        .size(0, 25));
        body.add(row(7, preview, inspect));
        body.add(
                label(() -> page == 0 ? Catalog.examples[index] : snippets[page])
                        .size(0, 24)
                        .paint(
                                (c, n, t) -> {
                                    c.round(n.bounds(), 5, 0xff080e1f);
                                    ((Art) c)
                                            .type(
                                                    n.bounds().inset(5),
                                                    n.caption(),
                                                    new Type(
                                                            face("mcsquad_ui:font/" + fonts[2]),
                                                            8,
                                                            0,
                                                            0,
                                                            CENTER,
                                                            CENTER,
                                                            false,
                                                            true),
                                                    mint);
                                }));
        stage = panel().paint((c, n, t) -> paintLab((Art) c, n.bounds()));
        if (id != 0) preview.add(stage);
        if (id == 4) skin = 0;
        switch (id) {
            case 0 -> sample();
            case 1 -> {
                control("Luz", () -> glow = !glow);
                control("Textura", () -> texture = !texture);
                sliderControl("Opacidad");
                inspect.add(label("AA   /   9-slice"));
            }
            case 2 -> {
                control("Fuente   →", () -> faceId = (faceId + 1) % 3);
                control("Negrita", () -> bold = !bold);
                control("Alineación", () -> alignment = (alignment + 1) % 3);
                sliderControl("Tamaño");
                inspect.add(label("Tracking"));
                inspect.add(
                        slider(
                                tracking * 5,
                                v -> {
                                    tracking = v / 5;
                                    body.invalidate();
                                }));
            }
            case 3 -> {
                shift = button("Pulsa", () -> clicks++).size(54, 24).paint((c, n, t) -> {});
                preview.add(shift);
                control("Pausa / Play", () -> active = !active);
                control("Reiniciar", () -> phase = 0);
                control("Curva   →", () -> curve = (curve + 1) % 4);
                sliderControl("Duración");
                inspect.add(label(() -> "Clics  " + clicks));
            }
            case 4 -> {
                control("Color   →", () -> skin = (skin + 1) % 3);
                control("Fuente   →", () -> faceId = (faceId + 1) % 3);
                control("Textura", () -> texture = !texture);
                control("Halo", () -> glow = !glow);
                sliderControl("Borde");
                control(
                        "Abrir tema",
                        () -> {
                            var gallery = new Gallery();
                            gallery.switchTo(skin);
                            minecraft.gui.setScreen(new Showcase(gallery));
                        });
            }
            case 5 -> {
                control("Abrir slots", Studio::inventory);
                inspect.add(label("F8   /   mundo"));
            }
            case 6 -> {
                for (int i = 0; i < 6; i++) {
                    int j = i;
                    control(
                            List.of("Jugador", "Entidad", "Bloque", "Prisma", "Skin", "Equipo")
                                    .get(i),
                            () -> {
                                model = j;
                                subject = null;
                            });
                }
                control("Luz", () -> bright = !bright);
                control("Girar / Pausa", () -> active = !active);
                sliderControl("Zoom");
                inspect.add(slider(.5, v -> phase = v));
            }
            case 7 -> {
                control("Activar HUD", Studio::toggle);
                control("Volver al juego", this::onClose);
                inspect.add(label("F9   /   HUD"));
            }
            case 8 -> {
                control("Exportar CSV", Studio::export);
                inspect.add(label(() -> Studio.status));
                inspect.add(label("VRAM   ≈   RGBA"));
            }
        }
        last = System.nanoTime();
    }

    private void control(String title, Runnable action) {
        inspect.add(
                button(
                                title,
                                () -> {
                                    action.run();
                                    body.invalidate();
                                })
                        .paint(
                                (c, n, t) -> {
                                    c.frame(
                                            n.bounds(),
                                            5,
                                            n.focused() ? mint : 0xff435374,
                                            n.pressed()
                                                    ? 0xff665894
                                                    : n.hovered() ? 0xff425378 : 0xff303d5d);
                                    type((Art) c, n.bounds().inset(2), n.caption(), 8, white, true);
                                }));
    }

    private void sliderControl(String title) {
        inspect.add(label(title));
        inspect.add(
                slider(
                        amount,
                        v -> {
                            amount = v;
                            body.invalidate();
                        }));
    }

    private void sample() {
        demo = Catalog.make(index, this::act, () -> amount);
        demo.disabled(disabled).selected(selected);
        int h =
                switch (index) {
                    case 7 -> 88;
                    case 1, 4, 15, 18 -> 56;
                    default -> 24;
                };
        demo.size(
                index == 18 || index == 1 || index == 4 || index == 15
                        ? 56
                        : 100 + (int) (65 * amount),
                h);
        if (index == 1 || index == 4 || index == 15)
            demo.paint(
                    (c, n, t) -> {
                        c.frame(n.bounds(), 9, n.hovered() ? mint : lilac, 0xff212743);
                        ((Art) c).image(n.bounds().inset(n.pressed() ? 11 : 5), icons[skin], true);
                    });
        if (index == 0)
            demo.paint(
                    (c, n, t) -> {
                        c.frame(
                                n.bounds(),
                                7,
                                n.focused() ? white : t.edge(),
                                n.disabled()
                                        ? muted
                                        : n.pressed()
                                                ? 0xff6798ff
                                                : n.hovered()
                                                        ? white
                                                        : n.selected() ? lilac : mint);
                        type((Art) c, n.bounds(), n.caption(), 10, t.panel(), true);
                    });
        preview.add(demo);
        if (index == 16) {
            help = tooltip(demo, "Ayuda contextual").size(93, 18);
            root.add(help);
        }
        preview.add(
                label(() -> Catalog.names[index] + "    /    " + (index + 1) + " · 19")
                        .size(0, 18)
                        .anchor(CENTER, START));
        preview.add(
                label(
                                () ->
                                        (demo.disabled()
                                                        ? "disabled"
                                                        : demo.pressed()
                                                                ? "pressed"
                                                                : demo.hovered()
                                                                        ? "hover"
                                                                        : demo.focused()
                                                                                ? "focused"
                                                                                : demo.selected()
                                                                                        ? "selected"
                                                                                        : "normal")
                                                + "   •   "
                                                + clicks)
                        .size(0, 15)
                        .anchor(CENTER, END));
        inspect.add(label(() -> result));
        inspect.add(row(3, button("‹", () -> cycle(-1)), button("›", () -> cycle(1))));
        control("Disabled", () -> demo.disabled(disabled = !disabled));
        control("Selected", () -> demo.selected(selected = !selected));
        inspect.add(label("Valor / ancho"));
        inspect.add(
                slider(
                        amount,
                        v -> {
                            amount = v;
                            if (h != 56) demo.size(100 + (int) (65 * v), h);
                        }));
        control("Icono   →", () -> skin = (skin + 1) % 3);
    }

    private void cycle(int d) {
        index = Math.floorMod(index + d, 19);
        open(0);
    }

    private void act() {
        clicks++;
        if (index == 9) {
            Node dialog = dialog().size(190, 99).padding(14);
            dialog.add(
                    column(
                            5,
                            label("Confirmar acción"),
                            button("Cerrar", () -> root.remove(dialog))));
            root.add(dialog);
        } else if (index == 17) {
            if (notice != null) root.remove(notice);
            notice = toast("Guardado").size(100, 18).anchor(CENTER, START);
            root.add(notice);
            noticeTime = System.nanoTime() * 1e-9;
        }
    }

    private void paintLab(Art a, Box b) {
        int cx = b.x() + b.w() / 2, cy = b.y() + b.h() / 2;
        int r = Math.min(b.w() / 5, b.h() / 4);
        switch (page) {
            case 1 -> {
                if (glow)
                    a.paint(circle(cx, cy, 2 * r), radial(cx, cy, 2 * r, 0xff765be0, 0x00212147));
                var path = corners(new Box(12, 12, 104, 104), 28, 6, 28, 6);
                var shadow = shadow(128, 128, path, 0x79000000, 0, 3, 6, false);
                Box tile = new Box(cx - 2 * r, cy - r, 2 * r, 2 * r);
                a.nine(tile.inset(-Math.min(3, r / 10)), shadow, 38, Math.min(13, r / 2), true);
                a.paint(
                        corners(
                                tile.inset(Math.min(5, r / 8)),
                                Math.min(18, r / 2),
                                4,
                                Math.min(18, r / 2),
                                4),
                        linear(tile.x(), tile.y(), cx, cy + r, mint, lilac));
                Box orb = new Box(cx, cy - r, 2 * r, 2 * r);
                if (texture) a.image(orb, mask(icons[0], circle(128, 128, 118)), true);
                else a.image(orb, blur(icons[1], 8), true);
                a.paint(circle(cx, cy, r * .55), rgba(Motion.color(0xffffff, white, amount)));
                type(
                        a,
                        new Box(b.x(), b.bottom() - 23, b.w(), 18),
                        "GRADIENT    /    MASK    /    BLUR",
                        8,
                        muted,
                        true);
            }
            case 2 -> {
                var f = face("mcsquad_ui:font/" + fonts[faceId]);
                type(a, new Box(b.x(), b.y() + 4, b.w(), 18), fonts[faceId], 9, mint, true);
                Box inner = new Box(b.x() + 8, b.y() + 26, b.w() - 16, b.h() - 31);
                a.type(
                        inner,
                        "Árbol de luz\n"
                                + "¿Dónde nacen las estrellas? La brújula señala el sur. Pingüino,"
                                + " café, corazón. 0123456789",
                        new Type(
                                bold ? f.deriveFont(Font.BOLD) : f,
                                8 + (float) amount * 13,
                                (float) tracking,
                                3,
                                Anchor.values()[alignment],
                                CENTER,
                                true,
                                false),
                        white);
            }
            case 4 -> {
                for (int i = 0; i < 3; i++) {
                    int w = b.w() / 3, x = b.x() + w * i;
                    Box card = new Box(x + 2, b.y() + 3, w - 4, b.h() - 6);
                    a.round(card, 8, new int[] {0xffe6e2ff, 0xff103430, 0xff082441}[i]);
                    int accent = new int[] {0xff7655d9, 0xffffce82, 0xff67f5ff}[(i + skin) % 3];
                    if (glow)
                        a.paint(
                                circle(x + w / 2, cy - 9, w * .46),
                                radial(x + w / 2, cy - 9, w * .46f, accent, accent & 0xffffff));
                    int d = Math.min(w - 14, b.h() / 2);
                    if (texture)
                        a.image(new Box(x + (w - d) / 2, cy - 9 - d / 2, d, d), icons[i], true);
                    a.stroke(corners(card.inset(2), 7, 7, 7, 7), .3f + (float) amount * 2, accent);
                    a.type(
                            new Box(x + 4, card.bottom() - 30, w - 8, 20),
                            List.of("Brisa", "El relicario", "Núcleo 07").get(i),
                            new Type(
                                    face("mcsquad_ui:font/" + fonts[(i + faceId) % 3]),
                                    9,
                                    0,
                                    0,
                                    CENTER,
                                    CENTER,
                                    false,
                                    true),
                            i == 0 ? 0xff28224b : white);
                }
            }
            case 5, 7 -> {
                type(
                        a,
                        b,
                        page == 5 ? "Inventario nativo  ·  F8" : "HUD en el mundo  ·  F9",
                        13,
                        mint,
                        true);
                type(
                        a,
                        new Box(b.x(), cy + 10, b.w(), 22),
                        minecraft.player == null ? "Entra en un mundo" : "Sesión local activa",
                        9,
                        muted,
                        false);
            }
            case 6 -> {
                if (minecraft.player == null) type(a, b, "Entra en un mundo", 12, white, true);
                else a.paint(circle(cx, cy, 2 * r), radial(cx, cy, 2 * r, 0xff385783, 0x00101930));
            }
        }
    }

    private void diagnostics(Art a, Box b) {
        var s = Studio.stats.latest();
        if (s == null) return;
        List<String> lines =
                new ArrayList<>(
                        List.of(
                                s.fps()
                                        + " FPS    ·    "
                                        + s.frame() / 1000000
                                        + " ms    ·    "
                                        + s.nodes()
                                        + " nodos",
                                "Raster "
                                        + s.raster() / 1000
                                        + " µs    /    envío CPU "
                                        + s.submit() / 1000
                                        + " µs",
                                s.bytes()
                                        + " B   ·   "
                                        + s.invalidations()
                                        + " cambios   ·   "
                                        + s.surfaces()
                                        + " capas",
                                "Heap "
                                        + s.heap() / 1048576
                                        + " MiB    /    nativo "
                                        + s.nativePixels() / 1024
                                        + " KiB",
                                "GPU estimada " + s.estimatedGpu() / 1024 + " KiB"));
        var stats = new TreeMap<String, LongSummaryStatistics>();
        for (var row : Studio.stats.samples())
            stats.computeIfAbsent(row.scenario(), k -> new LongSummaryStatistics())
                    .accept(row.frame());
        stats.forEach(
                (name, v) ->
                        lines.add(
                                name
                                        + "    /    "
                                        + Math.round(v.getAverage() / 1e6)
                                        + " ms    ·    n="
                                        + v.getCount()));
        int h = b.h() / lines.size(), i = 0;
        for (String line : lines) {
            type(a, new Box(b.x(), b.y() + h * i, b.w(), h), line, 9, i < 5 ? mint : white, i == 0);
            i++;
        }
    }

    private void motion(Art a, Box b) {
        type(
                a,
                new Box(b.x(), b.bottom() - 22, b.w(), 18),
                List.of("Linear", "Ease in", "Ease out", "Smooth").get(curve)
                        + "   /   "
                        + Math.round(500 + amount * 4000)
                        + " ms",
                9,
                white,
                true);
    }

    private void particles(GuiGraphicsExtractor g, Box b) {
        g.enableScissor(b.x(), b.y(), b.right(), b.bottom());
        try {
            var sheet =
                    layers.atlas(
                            "dots",
                            new Box(0, 0, 8, 128),
                            a -> {
                                for (int i = 0; i < 32; i++)
                                    for (int j = 0; j < 2; j++)
                                        a.paint(
                                                circle(j * 4 + 2, 4 * i + 2, j == 0 ? 1.5 : .7),
                                                rgba(Motion.color(0xffffff, mint, i / 31.)));
                            });
            if (sheet != null)
                Motion.particles(
                        65,
                        phase * 6,
                        (x, y, o, i) -> {
                            var m = g.pose();
                            m.pushMatrix();
                            try {
                                m.translate(
                                        (float) (b.x() + x * b.w() - 2),
                                        (float) (b.y() + y * b.h() - 2));
                                int opacity = (int) Math.round(o * 31);
                                float u = i % 4 == 0 ? 0 : .5f;
                                sheet.blit(
                                        g,
                                        new Box(0, 0, 4, 4),
                                        true,
                                        u,
                                        opacity / 32f,
                                        u + .5f,
                                        (opacity + 1) / 32f);
                            } finally {
                                m.popMatrix();
                            }
                        });
        } finally {
            g.disableScissor();
        }
    }

    private void viewport(GuiGraphicsExtractor g, Box b) {
        if (minecraft.player == null) return;
        if (subject == null)
            subject =
                    switch (model) {
                        case 0 -> minecraft.player;
                        case 4, 5 -> Specimen.avatar(model == 5);
                        case 1 -> Viewport.preview(new Cow(EntityTypes.COW, minecraft.level));
                        default ->
                                Viewport.preview(
                                        new ItemEntity(
                                                minecraft.level,
                                                0,
                                                0,
                                                0,
                                                model == 2
                                                        ? Items.CRAFTING_TABLE.getDefaultInstance()
                                                        : Specimen.prism()));
                    };
        float size =
                (float)
                        (Math.min(b.w(), b.h())
                                * (.22 + amount * .35)
                                * (model == 2 ? 2.4 : model == 3 ? .95 : 1));
        g.enableScissor(b.x(), b.y(), b.right(), b.bottom());
        try {
            Viewport view = new Viewport(b, size, (float) (phase * 2 * Math.PI), -.12f, 0);
            view.render(
                            g,
                            subject,
                            model >= 4 ? Specimen.skin() : null,
                            bright ? 0xf000f0 : 0x400040);
            view.exposure(g, bright ? 1 : .62f);
        } finally {
            g.disableScissor();
        }
    }

    @Override
    protected void compose(GuiGraphicsExtractor g) {
        long now = System.nanoTime();
        if (active) phase = (phase + (now - last) * 1e-9 / (.5 + amount * 4)) % 1;
        last = now;
        if (notice != null && now * 1e-9 - noticeTime > 2) {
            root.remove(notice);
            notice = null;
        }
        super.compose(g);
        if (stage != null) {
            Box b = stage.bounds();
            if (page == 3) {
                var easing =
                        switch (curve) {
                            case 1 -> Motion.IN;
                            case 2 -> Motion.OUT;
                            case 3 -> Motion.SMOOTH;
                            default -> Motion.LINEAR;
                        };
                double t = easing.applyAsDouble(1 - Math.abs(phase * 2 - 1));
                shift.layeredTransform(
                        new Pose(
                                (b.w() - 70) * (t - .5),
                                0,
                                1,
                                .42 * Math.sin(phase * 2 * Math.PI)));
                layers.draw(
                        "legend",
                        g,
                        new Box(b.x(), b.bottom() - 22, b.w(), 18),
                        revision(),
                        a -> motion(a, b));
                particles(g, b);
                var pose = shift.pose();
                var m = g.pose();
                m.pushMatrix();
                try {
                    m.translate(
                            (float) (pose.cx(shift.bounds()) + pose.dx()),
                            (float) pose.cy(shift.bounds()));
                    m.rotate((float) pose.angle());
                    Box box = new Box(-27, -12, 54, 24);
                    layers.draw(
                            "button",
                            g,
                            box,
                            revision(),
                            a -> {
                                a.round(
                                        box,
                                        7,
                                        shift.pressed() ? white : shift.hovered() ? lilac : mint);
                                type(a, box, "Pulsa", 10, theme.panel(), true);
                            });
                } finally {
                    m.popMatrix();
                }
            }
            if (page == 6) viewport(g, b);
            if (page == 8) layers.draw("diagnostics", g, b, ++frameId, a -> diagnostics(a, b));
        }
        Studio.stats.sample(
                switch (page) {
                    case 3 -> "animated";
                    case 6 -> "viewport";
                    case 8 -> "monitor";
                    default -> "static";
                },
                scene.components());
    }
}
