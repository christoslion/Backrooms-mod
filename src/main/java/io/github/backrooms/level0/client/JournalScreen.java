package io.github.backrooms.level0.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Act;
import io.github.backrooms.level0.player.Guide;
import io.github.backrooms.level0.player.JournalData;
import io.github.backrooms.level0.player.PlayerData;
import io.github.backrooms.level0.player.SecondAct;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * The Field Journal: every place the player has been, as squares, and every way between them that they
 * have taken, as arrows. Drag to move the page, scroll to zoom, click a square to read about it.
 * Reads the player's synced {@link JournalData} every frame, so it is never out of date.
 */
final class JournalScreen extends Screen {
    private static final int MARGIN = 14;
    /** The size of a square, and the distance between neighbouring positions in {@link Guide}. */
    private static final int CARD = 60, STEP = 52;
    private static final int PREVIEW_SIZE = 128;
    private static final float MIN_ZOOM = 0.35F, MAX_ZOOM = 2.5F;
    private static final int LINE = 10;

    private static final int COVER = 0xFF2B2119, PAPER = 0xFFD9CDA8, GRID = 0x18402C10, INK = 0xFF2E2416, FADED = 0xFF8A7A58;
    private static final int DRAWER = 0xFFEADFBF, LINK = 0xFF7A3A12, CARD_BACK = 0xFFF3EBD2, RUMOUR = 0x70402C10;

    /** One row of the drawer. A row with a target can be clicked. */
    private record Row(FormattedCharSequence text, int colour, @Nullable Guide target) {}

    private double panX, panY;
    private float zoom = 1.0F;
    private @Nullable Guide selected;
    private int drawerScroll;
    private boolean dragged;

    JournalScreen() {
        super(Component.translatable("item.backrooms_level0.field_journal"));
    }

    private static String key(Guide guide) {
        return "journal.backrooms_level0." + guide.place.id;
    }

    private JournalData journal() {
        return minecraft.player == null ? JournalData.EMPTY : PlayerData.journal(minecraft.player);
    }

    @Override
    protected void init() {
        if (panX == 0.0 && panY == 0.0) centreOn(Guide.LEVEL_0);
    }

    // ------------------------------------------------------------------ geometry

    private int drawerWidth() {
        return selected == null ? 0 : Math.min(190, (width - MARGIN * 2) / 2);
    }

    private int mapRight() {
        return width - MARGIN - drawerWidth();
    }

    private static double centreX(Guide guide) {
        return guide.x() * STEP;
    }

    private static double centreY(Guide guide) {
        return guide.y() * STEP;
    }

    private void centreOn(Guide guide) {
        panX = (MARGIN + mapRight()) / 2.0 - centreX(guide) * zoom;
        panY = height / 2.0 - centreY(guide) * zoom;
    }

    private @Nullable Guide cardAt(double mouseX, double mouseY) {
        if (mouseX < MARGIN || mouseX >= mapRight() || mouseY < MARGIN || mouseY >= height - MARGIN) return null;
        double x = (mouseX - panX) / zoom, y = (mouseY - panY) / zoom;
        Set<String> known = journal().nodes();
        for (Guide guide : Guide.values()) {
            if (known.contains(guide.place.id) && Math.abs(x - centreX(guide)) <= CARD / 2.0 && Math.abs(y - centreY(guide)) <= CARD / 2.0) return guide;
        }
        return null;
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int right = mapRight(), bottom = height - MARGIN;
        graphics.fill(MARGIN - 6, MARGIN - 6, width - MARGIN + 6, bottom + 6, COVER);
        Skins.tile(graphics, Skins.LEATHER, MARGIN - 6, MARGIN - 6, width - MARGIN + 6, bottom + 6);
        Skins.bevel(graphics, MARGIN - 6, MARGIN - 6, width - MARGIN + 6, bottom + 6);
        graphics.fill(MARGIN, MARGIN, right, bottom, PAPER);
        Skins.tile(graphics, Skins.PAPER, MARGIN, MARGIN, right, bottom);

        graphics.enableScissor(MARGIN, MARGIN, right, bottom);
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) panX, (float) panY);
        graphics.pose().scale(zoom, zoom);
        drawGrid(graphics);
        JournalData journal = journal();
        for (Act act : Act.values()) drawAct(graphics, journal, act);
        drawEdges(graphics, journal);
        Guide hovered = cardAt(graphics.mouseX(), graphics.mouseY());
        for (Guide guide : Guide.values()) {
            if (journal.nodes().contains(guide.place.id)) drawCard(graphics, guide, guide == hovered);
            else if (isRumoured(journal, guide)) drawUnknown(graphics, guide);
        }
        graphics.pose().popMatrix();
        label(graphics, MARGIN + 4, MARGIN + 4, title, INK);
        // Which act the reader has got to. There are only two.
        Component act = Component.translatable("journal.backrooms_level0.act." + (SecondAct.hasBegun(journal) ? 2 : 1));
        label(graphics, MARGIN + 12 + font.width(title), MARGIN + 4, act, SecondAct.hasBegun(journal) ? 0xFF9A2A22 : FADED);
        label(graphics, MARGIN + 4, MARGIN + 17, Component.translatable("journal.backrooms_level0.count",
                journal.nodes().size(), Guide.values().length), FADED);
        if (selected == null) label(graphics, MARGIN + 4, bottom - 16, Component.translatable("journal.backrooms_level0.help"), FADED);
        graphics.disableScissor();
        if (selected != null) drawDrawer(graphics, journal, selected, right, bottom);
        // Places that have no arrows have to explain themselves.
        if (hovered != null && JournalData.isApart(hovered.place)) tooltip(graphics, Component.translatable(key(hovered) + ".detour"));
    }

    /** What is known of an act, on a sheet of its own, with its title. It grows with the journal. */
    private void drawAct(GuiGraphicsExtractor graphics, JournalData journal, Act act) {
        int left = Integer.MAX_VALUE, top = Integer.MAX_VALUE, right = Integer.MIN_VALUE, bottom = Integer.MIN_VALUE;
        for (Guide guide : Guide.values()) {
            if (Act.of(guide.place) != act || !journal.nodes().contains(guide.place.id) && !isRumoured(journal, guide)) continue;
            left = Math.min(left, (int) centreX(guide));
            right = Math.max(right, (int) centreX(guide));
            top = Math.min(top, (int) centreY(guide));
            bottom = Math.max(bottom, (int) centreY(guide));
        }
        if (left > right) return;
        int margin = CARD / 2 + 11, colour = act == Act.ONE ? 0x6A5A20 : 0x7A2A22;
        graphics.fill(left - margin, top - margin - 16, right + margin, bottom + margin, 0x16000000 | colour);
        graphics.outline(left - margin, top - margin - 16, right - left + margin * 2, bottom - top + margin * 2 + 16, 0x50000000 | colour);
        Component title = Component.translatable("journal.backrooms_level0.act." + act.number + ".title");
        // As large as it can be without running over the edge.
        float scale = Math.min(1.4F, (right - left + margin * 2 - 8) / (float) Math.max(1, font.width(title)));
        graphics.pose().pushMatrix();
        graphics.pose().translate(left - margin + 5.0F, top - margin - 12.0F);
        graphics.pose().scale(scale, scale);
        graphics.text(font, title, 0, 0, 0xFF000000 | colour, false);
        graphics.pose().popMatrix();
    }

    private void tooltip(GuiGraphicsExtractor graphics, Component text) {
        List<FormattedCharSequence> lines = font.split(text, 190);
        int wide = lines.stream().mapToInt(font::width).max().orElse(0) + 8, high = lines.size() * LINE + 6;
        int x = Math.clamp(graphics.mouseX() + 10, MARGIN, Math.max(MARGIN, width - MARGIN - wide)), y = Math.clamp(graphics.mouseY() + 10, MARGIN, Math.max(MARGIN, height - MARGIN - high));
        graphics.fill(x - 1, y - 1, x + wide + 1, y + high + 1, COVER);
        graphics.fill(x, y, x + wide, y + high, DRAWER);
        for (int i = 0; i < lines.size(); i++) graphics.text(font, lines.get(i), x + 4, y + 4 + i * LINE, INK, false);
    }

    /** Text that stays readable on top of whatever has been moved underneath it. */
    private void label(GuiGraphicsExtractor graphics, int x, int y, Component text, int colour) {
        graphics.fill(x, y, x + font.width(text) + 6, y + 12, PAPER);
        graphics.text(font, text, x + 3, y + 2, colour, false);
    }

    private void drawGrid(GuiGraphicsExtractor graphics) {
        int left = (int) Math.floor((MARGIN - panX) / zoom), top = (int) Math.floor((MARGIN - panY) / zoom);
        int right = (int) Math.ceil((mapRight() - panX) / zoom), bottom = (int) Math.ceil((height - MARGIN - panY) / zoom);
        int step = 26;
        for (int x = Math.floorDiv(left, step) * step; x <= right; x += step) graphics.fill(x, top, x + 1, bottom, GRID);
        for (int y = Math.floorDiv(top, step) * step; y <= bottom; y += step) graphics.fill(left, y, right, y + 1, GRID);
    }

    private static boolean isRumoured(JournalData journal, Guide guide) {
        return journal.rumours().stream().anyMatch(edge -> edge.endsWith(">" + guide.place.id));
    }

    private void drawEdges(GuiGraphicsExtractor graphics, JournalData journal) {
        for (Guide a : Guide.values()) {
            for (Guide b : Guide.values()) {
                if (a == b) continue;
                boolean there = journal.knows(a.place.id, b.place.id), back = journal.knows(b.place.id, a.place.id);
                // A pair that is known in both directions is one arrow with two heads.
                if (there && !(back && a.ordinal() > b.ordinal())) drawArrow(graphics, a, b, back, false);
                else if (!there && !back && journal.rumours().contains(JournalData.edge(a.place.id, b.place.id))) drawArrow(graphics, a, b, false, true);
            }
        }
    }

    /** From the border of one square to the border of the other, along a rotated x axis. */
    private void drawArrow(GuiGraphicsExtractor graphics, Guide from, Guide to, boolean twoWay, boolean rumour) {
        double dx = centreX(to) - centreX(from), dy = centreY(to) - centreY(from), length = Math.hypot(dx, dy);
        double inset = (CARD / 2.0 + 4.0) / Math.max(Math.abs(dx), Math.abs(dy)) * length;
        int start = (int) Math.round(inset), end = (int) Math.round(length - inset);
        if (end <= start) return;
        int colour = rumour ? RUMOUR : from == selected || to == selected ? LINK : INK;
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) centreX(from), (float) centreY(from));
        graphics.pose().rotate((float) Math.atan2(dy, dx));
        if (rumour) {
            for (int x = start; x < end; x += 7) graphics.fill(x, -1, Math.min(x + 4, end), 1, colour);
        } else {
            graphics.fill(twoWay ? start + 5 : start, -1, end - 5, 1, colour);
        }
        drawHead(graphics, end, -1, colour);
        if (twoWay) drawHead(graphics, start, 1, colour);
        graphics.pose().popMatrix();
    }

    /** A filled triangle with its tip at x, growing in the given direction. */
    private static void drawHead(GuiGraphicsExtractor graphics, int tip, int direction, int colour) {
        for (int i = 0; i < 7; i++) {
            int x = tip + direction * i, half = (i + 2) / 2;
            graphics.fill(Math.min(x, x + direction), -half, Math.max(x, x + direction), half, colour);
        }
    }

    private void drawCard(GuiGraphicsExtractor graphics, Guide guide, boolean hovered) {
        int x = (int) centreX(guide) - CARD / 2, y = (int) centreY(guide) - CARD / 2;
        int tier = 0xFF000000 | guide.tier.colour;
        graphics.fill(x + 2, y + 3, x + CARD + 3, y + CARD + 3, 0x24000000);
        graphics.fill(x + 2, y + 2, x + CARD + 2, y + CARD + 2, 0x40000000);
        graphics.fill(x, y, x + CARD, y + CARD, tier);
        Skins.bevel(graphics, x, y, x + CARD, y + CARD);
        graphics.fill(x + 2, y + 2, x + CARD - 2, y + CARD - 2, CARD_BACK);
        graphics.fill(x + 3, y + 3, x + CARD - 3, y + 39, 0xFF2A2018);
        preview(graphics, guide, x + 4, y + 4, CARD - 8, 34);
        // Held by a strip of tape, like everything in here.
        Skins.part(graphics, Skins.TAPE, x + CARD / 2 - 10, y - 4, 0, guide.ordinal() % 3 * 7, 20, 7, 20, 21);
        graphics.centeredText(font, Component.translatable(key(guide) + ".number").getVisualOrderText(), x + CARD / 2, y + 7, 0xFFFFFFFF);
        // The name, shrunk until it fits.
        Component name = Component.translatable(key(guide) + ".name");
        float scale = Math.min(0.75F, (CARD - 8) / (float) Math.max(1, font.width(name)));
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + CARD / 2.0F, y + 43.0F);
        graphics.pose().scale(scale, scale);
        graphics.text(font, name, -font.width(name) / 2, 0, INK, false);
        graphics.pose().popMatrix();
        graphics.fill(x + 4, y + CARD - 7, x + CARD - 4, y + CARD - 5, tier);
        Skins.part(graphics, Skins.TIERS, x + CARD - 11, y + 30, guide.tier.ordinal() * 9, 0, 9, 9, 9 * Guide.Tier.values().length, 9);
        if (hovered || guide == selected) graphics.outline(x - 2, y - 2, CARD + 4, CARD + 4, guide == selected ? LINK : INK);
    }

    private void drawUnknown(GuiGraphicsExtractor graphics, Guide guide) {
        int x = (int) centreX(guide) - CARD / 2, y = (int) centreY(guide) - CARD / 2;
        graphics.fill(x, y, x + CARD, y + CARD, 0x28402C10);
        graphics.outline(x, y, CARD, CARD, RUMOUR);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + CARD / 2.0F, y + CARD / 2.0F - 12.0F);
        graphics.pose().scale(3.0F, 3.0F);
        graphics.text(font, "?", -font.width("?") / 2, 0, 0x90402C10, false);
        graphics.pose().popMatrix();
    }

    /** The picture of a place, cropped to the box. Textures are 128x128, in textures/gui/journal/(place).png. */
    private static void preview(GuiGraphicsExtractor graphics, Guide guide, int x, int y, int width, int height) {
        Identifier texture = BackroomsMod.id("textures/gui/journal/" + guide.place.id + ".png");
        int shown = Math.min(PREVIEW_SIZE, PREVIEW_SIZE * height / width);
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0.0F, (PREVIEW_SIZE - shown) / 2.0F, width, height,
                PREVIEW_SIZE, shown, PREVIEW_SIZE, PREVIEW_SIZE);
    }

    // ------------------------------------------------------------------ the drawer

    private int previewHeight() {
        return Math.min(90, height / 3);
    }

    private int rowsTop() {
        return MARGIN + previewHeight() + 10;
    }

    private void drawDrawer(GuiGraphicsExtractor graphics, JournalData journal, Guide guide, int left, int bottom) {
        int right = width - MARGIN;
        graphics.fill(left, MARGIN, right, bottom, DRAWER);
        Skins.tile(graphics, Skins.PAPER, left, MARGIN, right, bottom);
        graphics.fill(left, MARGIN, left + 2, bottom, COVER);
        graphics.fill(left + 2, MARGIN, left + 3, bottom, 0x40000000);
        graphics.fill(left + 3, MARGIN, left + 5, bottom, 0x1C000000);
        int tier = 0xFF000000 | guide.tier.colour;
        graphics.fill(left + 7, MARGIN + 5, right - 5, MARGIN + previewHeight() + 5, tier);
        preview(graphics, guide, left + 8, MARGIN + 6, right - left - 14, previewHeight() - 2);

        List<Row> rows = rows(journal, guide, right - left - 18);
        int visible = Math.max(1, (bottom - 4 - rowsTop()) / LINE);
        drawerScroll = Math.clamp(drawerScroll, 0, Math.max(0, rows.size() - visible));
        for (int i = 0; i < visible && i + drawerScroll < rows.size(); i++) {
            Row row = rows.get(i + drawerScroll);
            int y = rowsTop() + i * LINE;
            boolean hovered = row.target != null && graphics.mouseX() > left && graphics.mouseY() >= y && graphics.mouseY() < y + LINE;
            if (hovered) graphics.fill(left + 6, y - 1, right - 4, y + LINE - 1, 0x30402C10);
            graphics.text(font, row.text, left + 9, y, row.colour, false);
        }
        if (rows.size() > visible) {
            int track = bottom - 4 - rowsTop(), size = Math.max(8, track * visible / rows.size());
            int offset = (track - size) * drawerScroll / Math.max(1, rows.size() - visible);
            graphics.fill(right - 3, rowsTop() + offset, right - 1, rowsTop() + offset + size, FADED);
        }
    }

    private List<Row> rows(JournalData journal, Guide guide, int width) {
        List<Row> rows = new ArrayList<>();
        add(rows, Component.translatable(key(guide)), INK, null, width);
        add(rows, Component.translatable("journal.backrooms_level0.tier." + guide.tier.name().toLowerCase(Locale.ROOT)),
                0xFF000000 | guide.tier.colour, null, width);
        add(rows, Component.translatable("journal.backrooms_level0.act." + Act.of(guide.place).number), FADED, null, width);
        gap(rows);
        add(rows, Component.translatable(key(guide) + ".text"), INK, null, width);
        if (JournalData.isApart(guide.place)) add(rows, Component.translatable(key(guide) + ".detour"), INK, null, width);

        gap(rows);
        add(rows, Component.translatable("journal.backrooms_level0.ways"), FADED, null, width);
        int before = rows.size();
        for (Guide other : Guide.values()) {
            boolean there = journal.knows(guide.place.id, other.place.id), back = journal.knows(other.place.id, guide.place.id);
            if (!there && !back) continue;
            String arrow = there && back ? "both" : there ? "out" : "in";
            add(rows, Component.translatable("journal.backrooms_level0.way." + arrow, Component.translatable(key(other))), LINK, other, width);
        }
        if (rows.size() == before) add(rows, Component.translatable("journal.backrooms_level0.ways.none"), INK, null, width);

        gap(rows);
        add(rows, Component.translatable("journal.backrooms_level0.notes"), FADED, null, width);
        Set<String> notes = journal.notesAbout(guide.place.id);
        int missing = 0;
        for (String note : guide.notes) {
            if (!notes.contains(note)) missing++;
        }
        for (String note : notes) {
            boolean loot = note.startsWith("loot.");
            Component line = loot ? Component.translatable("journal.backrooms_level0.found", Component.translatable("item.backrooms_level0." + note.substring(5)))
                    : Component.translatable("journal.backrooms_level0." + note);
            add(rows, line, INK, null, width);
            String detail = "journal.backrooms_level0." + note + ".text";
            if (!loot && Language.getInstance().has(detail)) add(rows, Component.translatable(detail), FADED, null, width);
        }
        if (missing > 0) add(rows, Component.translatable("journal.backrooms_level0.missing", missing), FADED, null, width);
        else if (notes.isEmpty()) add(rows, Component.translatable("journal.backrooms_level0.nothing"), FADED, null, width);
        return rows;
    }

    private static void gap(List<Row> rows) {
        rows.add(new Row(FormattedCharSequence.EMPTY, 0, null));
    }

    private void add(List<Row> rows, Component text, int colour, @Nullable Guide target, int width) {
        for (FormattedCharSequence line : font.split(text, width)) rows.add(new Row(line, colour, target));
    }

    // ------------------------------------------------------------------ input

    private void select(@Nullable Guide guide, boolean follow) {
        if (guide != selected) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN));
        selected = guide;
        drawerScroll = 0;
        if (guide != null && (follow || (centreX(guide) + CARD / 2.0) * zoom + panX > mapRight())) centreOn(guide);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        dragged = false;
        if (selected != null && event.x() > mapRight()) {
            int row = Mth.floor((event.y() - rowsTop()) / LINE) + drawerScroll;
            List<Row> rows = rows(journal(), selected, drawerWidth() - 18);
            if (event.y() >= rowsTop() && row >= 0 && row < rows.size() && rows.get(row).target != null) select(rows.get(row).target, true);
            return true;
        }
        return super.mouseClicked(event, doubleClick) || event.isLeftMouse();
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (event.x() > mapRight()) return false;
        dragged |= Math.abs(dx) + Math.abs(dy) > 0.5;
        panX += dx;
        panY += dy;
        return true;
    }

    /** A click only counts as one if the page was not dragged in between. */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!dragged && event.x() <= mapRight() && event.isLeftMouse()) select(cardAt(event.x(), event.y()), false);
        dragged = false;
        return super.mouseReleased(event);
    }

    /** Zooms around the mouse pointer, so that whatever is under it stays there. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (selected != null && mouseX > mapRight()) {
            drawerScroll = Math.max(0, drawerScroll - (int) Math.signum(scrollY) * 3);
            return true;
        }
        float next = Math.clamp(zoom * (float) Math.pow(1.15, scrollY), MIN_ZOOM, MAX_ZOOM);
        panX = mouseX - (mouseX - panX) * next / zoom;
        panY = mouseY - (mouseY - panY) * next / zoom;
        zoom = next;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
