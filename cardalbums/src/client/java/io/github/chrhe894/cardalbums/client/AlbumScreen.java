package io.github.chrhe894.cardalbums.client;

import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.card.AlbumContents;
import io.github.chrhe894.cardalbums.item.AlbumItem;
import io.github.chrhe894.cardalbums.network.AlbumActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.InteractionHand;
import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.card.CardLists;
import io.github.chrhe894.cardalbums.record.CardRecord;
import io.github.chrhe894.cardalbums.record.CardRecords;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The album, opened like a book: two pages side by side, page-turn arrows, and a grid of card slots on each page. A found
 * card shows the mob as a 3D model (or the food), and its name. A card not found yet shows the same picture as a dark
 * shape (a faded food), with the name, so the player knows what to look for. Each group of the Bestiary starts on a new
 * page with its name and count.
 *
 * A card in the album is bright. A card the player has found but not put in is dark with a normal name, and one never
 * found is dark with a faint name. Clicking a card in the album takes it out; the button puts in all the album's cards from
 * the inventory. Both are done by the server.
 */
public class AlbumScreen extends Screen {
	private static final int PAGE_WIDTH = 146;
	private static final int PAGE_HEIGHT = 180;
	private static final int SPREAD_WIDTH = PAGE_WIDTH * 2 + 8;
	private static final int COLUMNS = 3;
	private static final int ROWS = 3;
	private static final int PER_PAGE = COLUMNS * ROWS;
	private static final int SLOT_WIDTH = 42;
	private static final int SLOT_HEIGHT = 46;

	private static final int COLOR_COVER = 0xFF5A2E16;
	private static final int COLOR_COVER_EDGE = 0xFF3A1C0C;
	private static final int COLOR_PAGE = 0xFFF3E9D2;
	private static final int COLOR_PAGE_SHADE = 0xFFE3D5B6;
	private static final int COLOR_FOLD = 0xFFCDBE9C;
	private static final int COLOR_TEXT = 0xFF3F2A14;
	private static final int COLOR_TEXT_FAINT = 0xFF8C7656;
	private static final int COLOR_SLOT = 0xFFE8DCC0;
	private static final int COLOR_SLOT_FOUND = 0xFFFBF5E6;
	private static final int COLOR_FADE = 0xB0E8DCC0;
	private static final int COLOR_HOVER = 0x30FFFFFF;

	/** One page: a heading and up to nine cards. */
	private record Page(Component name, List<CardId> group, List<CardId> cards) {
	}

	private final Album album;
	private final InteractionHand hand;
	private final List<Page> pages = new ArrayList<>();
	private final MobPortraits portraits = new MobPortraits();
	/** The left page of the open spread (always even). */
	private int spread;
	private PageButton forward;
	private PageButton back;

	public AlbumScreen(Album album, InteractionHand hand) {
		super(Component.translatable("item.cardalbums." + album.key()));
		this.album = album;
		this.hand = hand;
	}

	@Override
	protected void init() {
		buildPages();
		// Ask the server for fresh statistics, as the vanilla statistics screen does; the counts update when they arrive.
		if (this.minecraft.getConnection() != null) {
			this.minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
		}
		int left = left();
		int top = top();
		this.back = this.addRenderableWidget(new PageButton(left + 18, top + PAGE_HEIGHT - 22, false, button -> turn(-2), true));
		this.forward = this.addRenderableWidget(new PageButton(left + SPREAD_WIDTH - 41, top + PAGE_HEIGHT - 22, true, button -> turn(2), true));
		this.addRenderableWidget(
			Button.builder(Component.translatable("screen.cardalbums.put_in_all"), button -> send(AlbumActionPayload.PUT_IN_ALL, ""))
				.pos(this.width / 2 - 152, top + PAGE_HEIGHT + 8).width(150).build()
		);
		this.addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).pos(this.width / 2 + 2, top + PAGE_HEIGHT + 8).width(150).build()
		);
		updateButtons();
	}

	private void buildPages() {
		this.pages.clear();
		if (this.album == Album.BESTIARY) {
			for (CardLists.Group group : CardLists.Group.values()) {
				List<CardId> cards = CardLists.mobs().stream()
					.filter(e -> e.group() == group)
					.map(e -> new CardId(this.album, e.id()))
					.toList();
				addPages(Component.translatable("group.cardalbums." + group.name().toLowerCase(Locale.ROOT)), cards);
			}
		} else {
			addPages(Component.translatable("album.cardalbums.pantry"), CardLists.cards(this.album));
		}
	}

	private void addPages(Component name, List<CardId> cards) {
		for (int i = 0; i < cards.size(); i += PER_PAGE) {
			this.pages.add(new Page(name, cards, cards.subList(i, Math.min(cards.size(), i + PER_PAGE))));
		}
	}

	private void turn(int by) {
		this.spread = Math.clamp(this.spread + by, 0, Math.max(0, lastSpread()));
		updateButtons();
	}

	private int lastSpread() {
		return (this.pages.size() - 1) / 2 * 2;
	}

	private void updateButtons() {
		this.back.setVisible(this.spread > 0);
		this.forward.setVisible(this.spread < lastSpread());
	}

	private int left() {
		return (this.width - SPREAD_WIDTH) / 2;
	}

	private int top() {
		return Math.max(4, (this.height - PAGE_HEIGHT - 30) / 2);
	}

	private static CardRecord record() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.player == null ? CardRecord.EMPTY : CardRecords.of(minecraft.player);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		int left = left();
		int top = top();
		// The cover, a little larger than the pages, and the two pages with the fold in the middle.
		graphics.fill(left - 6, top - 6, left + SPREAD_WIDTH + 6, top + PAGE_HEIGHT + 6, COLOR_COVER_EDGE);
		graphics.fill(left - 5, top - 5, left + SPREAD_WIDTH + 5, top + PAGE_HEIGHT + 5, COLOR_COVER);
		graphics.fill(left, top, left + PAGE_WIDTH, top + PAGE_HEIGHT, COLOR_PAGE);
		graphics.fill(left + PAGE_WIDTH + 8, top, left + SPREAD_WIDTH, top + PAGE_HEIGHT, COLOR_PAGE);
		graphics.fill(left + PAGE_WIDTH - 6, top, left + PAGE_WIDTH, top + PAGE_HEIGHT, COLOR_PAGE_SHADE);
		graphics.fill(left + PAGE_WIDTH + 8, top, left + PAGE_WIDTH + 14, top + PAGE_HEIGHT, COLOR_PAGE_SHADE);
		graphics.fill(left + PAGE_WIDTH, top, left + PAGE_WIDTH + 8, top + PAGE_HEIGHT, COLOR_FOLD);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		CardRecord record = record();
		AlbumContents contents = contents();
		int left = left();
		int top = top();
		for (int side = 0; side < 2; side++) {
			int index = this.spread + side;
			if (index >= this.pages.size()) {
				continue;
			}
			int pageLeft = side == 0 ? left : left + PAGE_WIDTH + 8;
			drawPage(graphics, this.pages.get(index), index, pageLeft, top, record, contents);
		}
	}

	private void drawPage(GuiGraphicsExtractor graphics, Page page, int index, int pageLeft, int top, CardRecord record, AlbumContents contents) {
		int center = pageLeft + PAGE_WIDTH / 2;
		long inAlbum = page.group().stream().filter(contents::contains).count();
		Component heading = Component.translatable("screen.cardalbums.heading", page.name(), inAlbum, page.group().size());
		graphics.text(this.font, heading, center - this.font.width(heading) / 2, top + 8, COLOR_TEXT, false);
		Component number = Component.literal(String.valueOf(index + 1));
		graphics.text(this.font, number, center - this.font.width(number) / 2, top + PAGE_HEIGHT - 12, COLOR_TEXT_FAINT, false);

		int gridLeft = pageLeft + (PAGE_WIDTH - COLUMNS * SLOT_WIDTH) / 2;
		int gridTop = top + 22;
		for (int i = 0; i < page.cards().size(); i++) {
			int x = gridLeft + (i % COLUMNS) * SLOT_WIDTH;
			int y = gridTop + (i / COLUMNS) * SLOT_HEIGHT;
			drawSlot(graphics, page.cards().get(i), x, y, record, contents);
		}
	}

	private void drawSlot(GuiGraphicsExtractor graphics, CardId card, int x, int y, CardRecord record, AlbumContents contents) {
		// found: the card is in the album. seen: the player was given it, but it is not in the album.
		boolean found = contents.contains(card);
		boolean seen = !found && record.hasBeenGiven(card);
		int x0 = x + 2;
		int y0 = y + 1;
		int x1 = x + SLOT_WIDTH - 2;
		int y1 = y + SLOT_HEIGHT - 3;
		graphics.fill(x0, y0, x1, y1, COLOR_FOLD);
		graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, found ? COLOR_SLOT_FOUND : COLOR_SLOT);

		// The picture, in the upper part of the slot.
		int px0 = x0 + 2;
		int py0 = y0 + 2;
		int px1 = x1 - 2;
		int py1 = y1 - 10;
		boolean drawn = false;
		if (card.album() == Album.BESTIARY) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(card.id());
			if (type != null) {
				drawn = this.portraits.draw(graphics, type, px0, py0, px1, py1, found);
			}
		}
		if (!drawn) {
			ItemStack picture = picture(card);
			int ix = (px0 + px1) / 2 - 8;
			int iy = (py0 + py1) / 2 - 8;
			graphics.item(picture, ix, iy);
			if (!found) {
				graphics.fill(ix, iy, ix + 16, iy + 16, COLOR_FADE);
			}
		}

		// The name, at half size so that most names fit. The tooltip shows the whole name.
		Component name = card.displayName();
		String text = name.getString();
		int maxWidth = (x1 - x0 - 2) * 2;
		if (this.font.width(text) > maxWidth) {
			text = this.font.plainSubstrByWidth(text, maxWidth - this.font.width("..")) + "..";
		}
		graphics.pose().pushMatrix();
		graphics.pose().translate((x0 + x1) / 2.0F, y1 - 7.0F);
		graphics.pose().scale(0.5F, 0.5F);
		graphics.text(this.font, text, -this.font.width(text) / 2, 0, found || seen ? COLOR_TEXT : COLOR_TEXT_FAINT, false);
		graphics.pose().popMatrix();

		// The count from the vanilla statistics, small in the top right corner.
		int count = count(card);
		if (count > 0) {
			String number = count > 9999 ? "9999+" : String.valueOf(count);
			graphics.pose().pushMatrix();
			graphics.pose().translate(x1 - 2.0F, y0 + 2.0F);
			graphics.pose().scale(0.5F, 0.5F);
			graphics.text(this.font, number, -this.font.width(number), 0, COLOR_TEXT_FAINT, false);
			graphics.pose().popMatrix();
		}

		int mx = graphics.mouseX();
		int my = graphics.mouseY();
		if (mx >= x0 && mx < x1 && my >= y0 && my < y1) {
			graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, COLOR_HOVER);
			Component state = Component.translatable(found ? "screen.cardalbums.in_album" : seen ? "screen.cardalbums.not_put_in" : "screen.cardalbums.not_found");
			Component times = Component.translatable(card.album() == Album.BESTIARY ? "screen.cardalbums.killed" : "screen.cardalbums.eaten", count)
				.withStyle(ChatFormatting.GRAY);
			graphics.setTooltipForNextFrame(this.font, List.of(name, state.copy().withStyle(ChatFormatting.GRAY), times), java.util.Optional.empty(), mx, my);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		CardId card = cardAt(event.x(), event.y());
		if (card != null && contents().contains(card)) {
			send(AlbumActionPayload.TAKE_OUT, card.key());
			return true;
		}
		return false;
	}

	/** The card whose slot is under the mouse on the open spread, or null. */
	private CardId cardAt(double mx, double my) {
		int top = top();
		for (int side = 0; side < 2; side++) {
			int index = this.spread + side;
			if (index >= this.pages.size()) {
				continue;
			}
			int pageLeft = side == 0 ? left() : left() + PAGE_WIDTH + 8;
			int gridLeft = pageLeft + (PAGE_WIDTH - COLUMNS * SLOT_WIDTH) / 2;
			int gridTop = top + 22;
			List<CardId> cards = this.pages.get(index).cards();
			for (int i = 0; i < cards.size(); i++) {
				int x = gridLeft + (i % COLUMNS) * SLOT_WIDTH;
				int y = gridTop + (i / COLUMNS) * SLOT_HEIGHT;
				if (mx >= x + 2 && mx < x + SLOT_WIDTH - 2 && my >= y + 1 && my < y + SLOT_HEIGHT - 3) {
					return cards.get(i);
				}
			}
		}
		return null;
	}

	private void send(int action, String card) {
		ClientPlayNetworking.send(new AlbumActionPayload(this.hand == InteractionHand.OFF_HAND, action, card));
	}

	/** The cards in the album the screen was opened from, read from the hand every frame so changes show at once. */
	private AlbumContents contents() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return AlbumContents.EMPTY;
		}
		ItemStack stack = minecraft.player.getItemInHand(this.hand);
		if (stack.getItem() instanceof AlbumItem albumItem && albumItem.album() == this.album) {
			return AlbumItem.contents(stack);
		}
		return AlbumContents.EMPTY;
	}

	/** How many times the player killed this mob or ate this food, from the vanilla statistics (also before the mod). */
	private int count(CardId card) {
		if (this.minecraft.player == null) {
			return 0;
		}
		StatsCounter stats = this.minecraft.player.getStats();
		if (card.album() == Album.BESTIARY) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(card.id());
			return type == null ? 0 : stats.getValue(Stats.ENTITY_KILLED.get(type));
		}
		Item item = BuiltInRegistries.ITEM.getValue(card.id());
		return item == null ? 0 : stats.getValue(Stats.ITEM_USED.get(item));
	}

	/** The item shown for a card when there is no 3D mob: the spawn egg, or the food. */
	private static ItemStack picture(CardId card) {
		if (card.album() == Album.BESTIARY) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(card.id());
			if (type != null) {
				var egg = net.minecraft.world.item.SpawnEggItem.byId(type);
				if (egg.isPresent()) {
					return new ItemStack(egg.get());
				}
			}
			return ItemStack.EMPTY;
		}
		Item item = BuiltInRegistries.ITEM.getValue(card.id());
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
