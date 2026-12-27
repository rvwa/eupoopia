package dev.euphoria.api.gui.alt;

import dev.euphoria.Euphoria;
import dev.euphoria.api.gui.alt.comp.CustomTextBox;
import dev.euphoria.api.gui.alt.comp.MicrosoftOAuthTranslation;
import dev.euphoria.api.gui.alt.comp.SessionChanger;
import dev.euphoria.api.gui.alt.comp.TokenEncryption;
import dev.euphoria.api.gui.main.background.MenuButton;
import dev.euphoria.managers.impl.ColorManager;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import javax.net.ssl.HttpsURLConnection;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class EuphoriaAltMenu extends GuiScreen {

    private static final ResourceLocation PLACEHOLDER_HEAD = new ResourceLocation("euphoria/gui/steve.png");
    private static final ResourceLocation ICON_MICROSOFT = new ResourceLocation("euphoria/gui/microsoft.png");
    private static final ResourceLocation ICON_COOKIE = new ResourceLocation("euphoria/gui/cookie.png");
    private static final ResourceLocation ICON_CRACKED = new ResourceLocation("euphoria/gui/minecraft.png");

    private static final String NUMBERS = "0123456789";
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM_SOURCE = new SecureRandom();
    private static final Gson gson = new Gson();

    private static final int FIELD_HEIGHT = 24;
    private static final int SIDE_PANEL_WIDTH = 160;
    private static final int ENTRY_HEIGHT = 28;
    private static final int ENTRY_PADDING = 4;
    private static final int LOGIN_BTN_SIZE = 64;
    private static final int LOGIN_BTN_SPACING = 12;
    private static final int AD_BANNER_HEIGHT = 22;
    private static final int LABEL_HEIGHT = 10;
    private static final int BTN_LABEL_GAP = 6;
    private static final int ICON_SIZE = 36;

    private static final String MOG_BASE = "https://mogalts.win/v1";
    private static final String AD_TEXT = "Get premium alts at mogalts.win";

    private static final String[] CATEGORIES = {"Hypixel Unbanned", "Donut Unbanned", "Hypixel Banned"};
    private static final Color[] CATEGORY_COLORS = {
            new Color(110, 231, 183),
            new Color(77, 166, 255),
            new Color(255, 100, 100)
    };

    private static final int API_ROW_HEIGHT = 28;
    private static final int API_PANEL_PADDING = 8;
    private static final int API_BUY_BTN_H = 18;
    private static final int API_BUY_BTN_W = 40;

    private final ArrayList<Integer> selectedAlts = new ArrayList<>();
    private final ArrayList<String> alts = new ArrayList<>();
    private final Map<String, ResourceLocation> headCache = new HashMap<>();
    private final Map<String, Boolean> headLoading = new HashMap<>();
    private final Map<String, Integer> headTries = new HashMap<>();

    private final MenuButton btnMicrosoft = new MenuButton("Microsoft", this::handleOAuthLogin);
    private final MenuButton btnCookie = new MenuButton("Cookie", this::handleCookieLogin);
    private final MenuButton btnCracked = new MenuButton("Cracked", () -> handleCrackedLogin(generateRandomString()));
    private final List<MenuButton> buyButtons = new ArrayList<>();
    private MenuButton connectButton;

    private CustomTextBox username, password;
    private String statusString = "";
    private boolean isLoggingIn = false;
    private int scrollOffset = 0;

    private String apiKey = "";
    private CustomTextBox apiKeyBox;
    private boolean apiKeyFocused = false;

    private int mogBalance = -1;
    private final int[] mogStock = {-1, -1, -1};
    private final int[] mogPrice = {-1, -1, -1};
    private boolean apiLoading = false;
    private String apiStatus = "";
    private boolean apiKeyEntered = false;
    private boolean buyingCategory = false;
    private int buyingIndex = -1;

    @Override
    public void initGui() {
        alts.clear();
        loadAltsFromFile();
        selectedAlts.clear();
        buttonList.clear();

        username = new CustomTextBox(0, 0, 0, FIELD_HEIGHT);
        username.setPlaceholder("Username");
        password = new CustomTextBox(0, 0, 0, FIELD_HEIGHT);
        password.setPlaceholder("Password");

        int apiPanelX = width - SIDE_PANEL_WIDTH + 5 + API_PANEL_PADDING;
        int apiPanelW = SIDE_PANEL_WIDTH - API_PANEL_PADDING * 2;
        apiKeyBox = new CustomTextBox(apiPanelX, 20, apiPanelW, FIELD_HEIGHT);
        apiKeyBox.setPlaceholder("API Key");
        apiKeyBox.setText(apiKey);

        initBuyButtons();
        initConnectButton();

        layoutLoginButtons();
        loadApiKey();

        super.initGui();
    }

    private void layoutLoginButtons() {
        int totalW = LOGIN_BTN_SIZE * 3 + LOGIN_BTN_SPACING * 2;
        int totalH = LOGIN_BTN_SIZE + BTN_LABEL_GAP + LABEL_HEIGHT;
        int startX = (width - totalW) / 2;
        int startY = (height - totalH) / 2;

        MenuButton[] btns = {btnMicrosoft, btnCookie, btnCracked};
        for (int i = 0; i < btns.length; i++) {
            MenuButton btn = btns[i];
            btn.x = startX + i * (LOGIN_BTN_SIZE + LOGIN_BTN_SPACING);
            btn.y = startY;
            btn.width = LOGIN_BTN_SIZE;
            btn.height = LOGIN_BTN_SIZE;
        }
    }

    private void initBuyButtons() {
        buyButtons.clear();
        int panelX = width - SIDE_PANEL_WIDTH + 5;
        int innerX = panelX + API_PANEL_PADDING;
        int innerW = SIDE_PANEL_WIDTH - API_PANEL_PADDING * 2;

        int connectBtnY = 14 + 14 + FIELD_HEIGHT + 6;
        int statusOffset = !apiStatus.isEmpty() ? 12 : 0;
        int startY = connectBtnY + API_BUY_BTN_H + 8 + statusOffset + 14 + 1 + 6;

        for (int i = 0; i < CATEGORIES.length; i++) {
            final int index = i;
            int rowY = startY + i * (API_ROW_HEIGHT + 4);
            int btnX = innerX + innerW - API_BUY_BTN_W - 2;
            int btnY = rowY + (API_ROW_HEIGHT - API_BUY_BTN_H) / 2;

            MenuButton buyBtn = new MenuButton("Buy", () -> {
                if (!buyingCategory && mogPrice[index] > 0 && mogStock[index] > 0 && mogBalance >= mogPrice[index]) {
                    buyCategory(index);
                }
            });
            buyBtn.x = btnX;
            buyBtn.y = btnY;
            buyBtn.width = API_BUY_BTN_W;
            buyBtn.height = API_BUY_BTN_H;
            buyButtons.add(buyBtn);
        }
    }

    private void initConnectButton() {
        int panelX = width - SIDE_PANEL_WIDTH + 5;
        int innerX = panelX + API_PANEL_PADDING;
        int innerW = SIDE_PANEL_WIDTH - API_PANEL_PADDING * 2;

        int connectBtnY = 14 + 14 + FIELD_HEIGHT + 6;
        connectButton = new MenuButton(apiKeyEntered ? "Refresh" : "Connect", () -> {
            String typed = apiKeyBox.getText().trim();
            if (!typed.isEmpty()) {
                apiKey = typed;
                apiKeyEntered = true;
                saveApiKey(apiKey);
                fetchApiData();
            }
        });
        connectButton.x = innerX;
        connectButton.y = connectBtnY;
        connectButton.width = innerW;
        connectButton.height = API_BUY_BTN_H;
    }

    private void drawLoginButtons(int mouseX, int mouseY) {
        MenuButton[] btns = {btnMicrosoft, btnCookie, btnCracked};
        ResourceLocation[] icons = {ICON_MICROSOFT, ICON_COOKIE, ICON_CRACKED};

        for (int i = 0; i < btns.length; i++) {
            MenuButton btn = btns[i];
            btn.updateHover(mouseX, mouseY);
            btn.renderBox();

            float iconX = btn.x + (btn.width - ICON_SIZE) / 2f;
            float iconY = btn.y + (btn.height - ICON_SIZE) / 2f;

            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            RenderUtils.drawImage(icons[i], iconX, iconY, ICON_SIZE, ICON_SIZE);
            GlStateManager.disableBlend();
            RenderUtils.resetColor();

            int labelWidth = FontUtils.getFont("sf", 18).getStringWidth(btn.label);
            int lx = (int) (btn.x + btn.width / 2f - labelWidth / 2f);
            int ly = (int) (btn.y + btn.height + BTN_LABEL_GAP);

            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            FontUtils.getFont("sf", 18).drawStringWithShadow(btn.label, lx, ly, btn.getTextColor());
            GlStateManager.disableBlend();
        }
    }

    private void loadAltsFromFile() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File file = new File(dir, "alts.txt");
        if (!dir.exists()) dir.mkdirs();
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && (line.startsWith("cracked|") || line.startsWith("microsoftOAuth|") || line.startsWith("cookie|")))
                    alts.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveAltsToFile() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File file = new File(dir, "alts.txt");
        try (PrintWriter out = new PrintWriter(file)) {
            for (String alt : alts) out.println(alt);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadApiKey() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File file = new File(dir, "mogkey.txt");
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine();
            if (line != null && !line.trim().isEmpty()) {
                apiKey = line.trim();
                apiKeyBox.setText(apiKey);
                apiKeyEntered = true;
                fetchApiData();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveApiKey(String key) {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "mogkey.txt");
        try (PrintWriter out = new PrintWriter(file)) {
            out.print(key);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void fetchApiData() {
        if (apiLoading || apiKey.isEmpty()) return;
        apiLoading = true;
        apiStatus = "Loading...";
        new Thread(() -> {
            try {
                JsonObject balanceResp = apiGet("/balance");
                int balance = 0;
                if (balanceResp.has("data") && balanceResp.get("data").isJsonObject()) {
                    balance = balanceResp.getAsJsonObject("data").get("balance").getAsInt();
                } else if (balanceResp.has("balance")) {
                    balance = balanceResp.get("balance").getAsInt();
                }

                JsonObject stockResp = apiGet("/stock");
                int[][] stockAndPrice = new int[3][2];
                for (int i = 0; i < 3; i++) {
                    stockAndPrice[i][0] = -1;
                    stockAndPrice[i][1] = -1;
                }

                if (stockResp.has("data") && stockResp.get("data").isJsonObject()) {
                    JsonObject data = stockResp.getAsJsonObject("data");
                    if (data.has("categories") && data.get("categories").isJsonArray()) {
                        JsonArray cats = data.getAsJsonArray("categories");
                        for (int i = 0; i < cats.size(); i++) {
                            JsonObject cat = cats.get(i).getAsJsonObject();
                            String name = cat.get("name").getAsString();
                            int count = cat.get("count").getAsInt();
                            int price = cat.get("price").getAsInt();
                            for (int j = 0; j < CATEGORIES.length; j++) {
                                if (CATEGORIES[j].equals(name)) {
                                    stockAndPrice[j][0] = count;
                                    stockAndPrice[j][1] = price;
                                }
                            }
                        }
                    }
                } else if (stockResp.has("categories") && stockResp.get("categories").isJsonArray()) {
                    JsonArray cats = stockResp.getAsJsonArray("categories");
                    for (int i = 0; i < cats.size(); i++) {
                        JsonObject cat = cats.get(i).getAsJsonObject();
                        String name = cat.get("name").getAsString();
                        int count = cat.get("count").getAsInt();
                        int price = cat.get("price").getAsInt();
                        for (int j = 0; j < CATEGORIES.length; j++) {
                            if (CATEGORIES[j].equals(name)) {
                                stockAndPrice[j][0] = count;
                                stockAndPrice[j][1] = price;
                            }
                        }
                    }
                }

                int finalBalance = balance;
                int[][] finalStock = stockAndPrice;
                mc.addScheduledTask(() -> {
                    mogBalance = finalBalance;
                    for (int i = 0; i < 3; i++) {
                        mogStock[i] = finalStock[i][0];
                        mogPrice[i] = finalStock[i][1];
                    }
                    apiStatus = "";
                    apiLoading = false;
                });
            } catch (Exception e) {
                e.printStackTrace();
                mc.addScheduledTask(() -> {
                    apiStatus = "Failed to load";
                    apiLoading = false;
                });
            }
        }).start();
    }

    private JsonObject apiGet(String endpoint) throws Exception {
        URL url = new URL(MOG_BASE + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("X-API-Key", apiKey);
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);

        int responseCode = conn.getResponseCode();
        InputStream is = responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            String response = sb.toString();
            if (response.isEmpty()) {
                throw new IOException("Empty response from server");
            }
            return new JsonParser().parse(response).getAsJsonObject();
        }
    }

    private void buyCategory(int index) {
        if (buyingCategory || apiKey.isEmpty() || mogBalance < mogPrice[index]) return;
        buyingCategory = true;
        buyingIndex = index;
        apiStatus = "Buying...";
        new Thread(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("category", CATEGORIES[index]);
                body.addProperty("amount", 1);
                JsonObject resp = apiPost("/buy", body);

                boolean success = false;
                if (resp.has("success")) {
                    success = resp.get("success").getAsBoolean();
                }

                if (success) {
                    JsonObject data = resp.getAsJsonObject("data");
                    String formatted = "";
                    if (data.has("formattedAccounts")) {
                        formatted = data.get("formattedAccounts").getAsString();
                    } else if (data.has("accounts")) {
                        JsonArray accounts = data.getAsJsonArray("accounts");
                        StringBuilder sb = new StringBuilder();
                        for (JsonElement elem : accounts) {
                            sb.append(elem.getAsString()).append("\n");
                        }
                        formatted = sb.toString();
                    }

                    String[] lines = formatted.split("\n");
                    for (String line : lines) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("=")) continue;
                        String altEntry = parseBoughtAlt(line, index);
                        if (altEntry != null) {
                            String finalEntry = altEntry;
                            mc.addScheduledTask(() -> {
                                alts.add(finalEntry);
                                saveAltsToFile();
                            });
                        }
                    }

                    int newBal = 0;
                    if (data.has("newBalance")) {
                        newBal = data.get("newBalance").getAsInt();
                    } else if (resp.has("balance")) {
                        newBal = resp.get("balance").getAsInt();
                    }

                    int finalNewBal = newBal;
                    mc.addScheduledTask(() -> {
                        mogBalance = finalNewBal;
                        if (index < mogStock.length && mogStock[index] > 0) mogStock[index]--;
                        apiStatus = "Bought!";
                        buyingCategory = false;
                        buyingIndex = -1;
                        fetchApiData();
                    });
                } else {
                    String err = "Unknown error";
                    if (resp.has("error")) {
                        err = resp.get("error").getAsString();
                    } else if (resp.has("message")) {
                        err = resp.get("message").getAsString();
                    }
                    String finalErr = err;
                    mc.addScheduledTask(() -> {
                        apiStatus = "Error: " + finalErr;
                        buyingCategory = false;
                        buyingIndex = -1;
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                mc.addScheduledTask(() -> {
                    apiStatus = "Buy failed";
                    buyingCategory = false;
                    buyingIndex = -1;
                });
            }
        }).start();
    }

    private JsonObject apiPost(String endpoint, JsonObject body) throws Exception {
        URL url = new URL(MOG_BASE + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("X-API-Key", apiKey);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(30000);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes("UTF-8"));
        }

        int responseCode = conn.getResponseCode();
        InputStream is = responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            String response = sb.toString();
            if (response.isEmpty()) {
                throw new IOException("Empty response from server");
            }
            return new JsonParser().parse(response).getAsJsonObject();
        }
    }

    private String parseBoughtAlt(String line, int categoryIndex) {
        try {
            String email = null, pass = null, token = null, gamertag = null;
            if (line.startsWith("[")) {
                int close = line.indexOf(']');
                if (close != -1) gamertag = line.substring(1, close);
                line = line.substring(close + 1);
            }
            String[] pipeParts = line.split("\\|");
            if (pipeParts.length >= 1) {
                String[] credParts = pipeParts[0].trim().split(":");
                if (credParts.length >= 2) {
                    email = credParts[0].trim();
                    pass = credParts[1].trim();
                }
            }
            for (String part : pipeParts) {
                part = part.trim();
                if (part.startsWith("mctoken:")) {
                    token = part.substring("mctoken:".length()).trim();
                }
            }
            String name = gamertag != null ? gamertag : (email != null ? email : "Unknown");
            if (token != null && !token.isEmpty()) {
                return "microsoftOAuth|" + name;
            }
            return "cracked|" + name;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        Gui.drawRect2(0, 0, width, 5, ColorManager.getEuphoriaAccent().getRGB());

        drawSidePanel(mouseX, mouseY);
        drawAdPanel(mouseX, mouseY);
        drawLoginButtons(mouseX, mouseY);
        drawAdBanner();

        if (statusString != null && !statusString.isEmpty()) {
            int statusY = (height - (LOGIN_BTN_SIZE + BTN_LABEL_GAP + LABEL_HEIGHT)) / 2 + LOGIN_BTN_SIZE + BTN_LABEL_GAP + LABEL_HEIGHT + 8;
            GlStateManager.enableBlend();
            FontUtils.getFont("sf", 18).drawCenteredString(statusString, width / 2, statusY, new Color(160, 160, 160).getRGB());
            GlStateManager.disableBlend();
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawSidePanel(int mouseX, int mouseY) {
        Gui.drawRect2(0, 5, SIDE_PANEL_WIDTH, height - 5, new Color(14, 15, 15, 230).getRGB());

        int visibleEntries = (height - 34) / ENTRY_HEIGHT;
        int startIndex = scrollOffset;
        int endIndex = Math.min(startIndex + visibleEntries, alts.size());

        enableScissor(0, 8, SIDE_PANEL_WIDTH, height - 8);

        for (int i = startIndex; i < endIndex; i++) {
            String alt = alts.get(i);
            int entryY = 8 + (i - startIndex) * ENTRY_HEIGHT;
            boolean selected = selectedAlts.contains(i);
            boolean hovered = mouseX >= 0 && mouseX <= SIDE_PANEL_WIDTH && mouseY >= entryY && mouseY < entryY + ENTRY_HEIGHT;

            if (selected) {
                Gui.drawRect2(0, entryY, SIDE_PANEL_WIDTH, ENTRY_HEIGHT, new Color(60, 40, 80, 180).getRGB());
                Gui.drawRect2(0, entryY, 2, ENTRY_HEIGHT, ColorManager.getEuphoriaAccent().getRGB());
            } else if (hovered) {
                Gui.drawRect2(0, entryY, SIDE_PANEL_WIDTH, ENTRY_HEIGHT, new Color(30, 32, 32, 150).getRGB());
            }

            String[] parts = alt.split("\\|");
            String type = parts[0];
            String name = parts.length > 1 ? parts[1] : "Unknown";
            String uuid = parts.length > 2 ? parts[2] : null;

            if (uuid != null) loadHead(uuid);

            int headSize = ENTRY_HEIGHT - ENTRY_PADDING * 2;
            ResourceLocation head = uuid != null ? headCache.getOrDefault(uuid, PLACEHOLDER_HEAD) : PLACEHOLDER_HEAD;

            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            RenderUtils.drawImage(head, ENTRY_PADDING, entryY + ENTRY_PADDING, headSize, headSize);
            GlStateManager.disableBlend();

            Color typeColor;
            String typeLabel;
            switch (type) {
                case "microsoftOAuth":
                    typeColor = new Color(77, 166, 255);
                    typeLabel = "Microsoft";
                    break;
                case "cookie":
                    typeColor = new Color(245, 158, 11);
                    typeLabel = "Cookie";
                    break;
                default:
                    typeColor = new Color(110, 231, 183);
                    typeLabel = "Cracked";
                    break;
            }

            int textX = ENTRY_PADDING + headSize + 6;
            int nameY = entryY + ENTRY_PADDING + 1;
            int typeY = nameY + 10;

            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            FontUtils.getFont("sf", 18).drawStringWithShadow(name, textX, nameY, new Color(255, 255, 255).getRGB());
            FontUtils.getFont("sf", 18).drawStringWithShadow(typeLabel, textX, typeY, typeColor.getRGB());
            GlStateManager.disableBlend();
        }

        disableScissor();
    }

    private void drawAdPanel(int mouseX, int mouseY) {
        int panelX = width - SIDE_PANEL_WIDTH + 5;
        Gui.drawRect2(panelX, 5, SIDE_PANEL_WIDTH, height - 5, new Color(14, 15, 15, 230).getRGB());

        enableScissor(panelX, 8, SIDE_PANEL_WIDTH, height - 8);

        int innerX = panelX + API_PANEL_PADDING;
        int innerW = SIDE_PANEL_WIDTH - API_PANEL_PADDING * 2;
        int curY = 14;

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        FontUtils.getFont("sf", 18).drawStringWithShadow("Mogalts API", innerX, curY, ColorManager.getEuphoriaAccent().getRGB());
        GlStateManager.disableBlend();

        curY += 14;

        apiKeyBox.xPosition = innerX;
        apiKeyBox.yPosition = curY;
        apiKeyBox.setWidth(innerW);
        apiKeyBox.drawTextBox();

        curY += FIELD_HEIGHT + 6;

        if (connectButton != null) {
            connectButton.updateHover(mouseX, mouseY);
            connectButton.renderBox();

            int connectLabelW = FontUtils.getFont("sf", 18).getStringWidth(connectButton.label);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            FontUtils.getFont("sf", 18).drawStringWithShadow(connectButton.label,
                    connectButton.x + connectButton.width / 2 - connectLabelW / 2,
                    connectButton.y + connectButton.height / 2 - 4,
                    connectButton.getTextColor());
            GlStateManager.disableBlend();
        }

        curY += API_BUY_BTN_H + 8;

        if (!apiStatus.isEmpty()) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            FontUtils.getFont("sf", 18).drawStringWithShadow(apiStatus, innerX, curY, new Color(160, 160, 160).getRGB());
            GlStateManager.disableBlend();
            curY += 12;
        }

        if (apiKeyEntered && mogBalance >= 0) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            FontUtils.getFont("sf", 18).drawStringWithShadow("Balance: " + mogBalance + "cr", innerX, curY, new Color(200, 200, 200).getRGB());
            GlStateManager.disableBlend();
            curY += 14;

            Gui.drawRect2(innerX, curY, innerW, 1, new Color(40, 42, 42).getRGB());
            curY += 6;

            for (int i = 0; i < CATEGORIES.length; i++) {
                int rowY = curY;
                boolean rowHovered = mouseX >= innerX && mouseX <= innerX + innerW && mouseY >= rowY && mouseY < rowY + API_ROW_HEIGHT;

                if (rowHovered) {
                    Gui.drawRect2(innerX, rowY, innerW, API_ROW_HEIGHT, new Color(30, 32, 32, 150).getRGB());
                }

                Gui.drawRect2(innerX, rowY, 2, API_ROW_HEIGHT, CATEGORY_COLORS[i].getRGB());

                String shortName = CATEGORIES[i];
                int stockVal = mogStock[i];
                int priceVal = mogPrice[i];
                String stockStr = stockVal >= 0 ? String.valueOf(stockVal) : "?";
                String priceStr = priceVal >= 0 ? priceVal + "cr" : "?";

                int nameY2 = rowY + 3;
                int subY = nameY2 + 10;

                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                FontUtils.getFont("sf", 18).drawStringWithShadow(shortName, innerX + 6, nameY2, CATEGORY_COLORS[i].getRGB());
                FontUtils.getFont("sf", 18).drawStringWithShadow(stockStr + " | " + priceStr, innerX + 6, subY, new Color(120, 120, 120).getRGB());
                GlStateManager.disableBlend();

                if (i < buyButtons.size()) {
                    MenuButton buyBtn = buyButtons.get(i);
                    buyBtn.updateHover(mouseX, mouseY);
                    buyBtn.renderBox();

                    String buyLabel = (buyingIndex == i) ? "..." : "Buy";
                    int buyLabelW = FontUtils.getFont("sf", 18).getStringWidth(buyLabel);

                    GlStateManager.enableBlend();
                    GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                    FontUtils.getFont("sf", 18).drawStringWithShadow(buyLabel,
                            buyBtn.x + buyBtn.width / 2 - buyLabelW / 2,
                            buyBtn.y + buyBtn.height / 2 - 4,
                            buyBtn.getTextColor());
                    GlStateManager.disableBlend();
                }

                curY += API_ROW_HEIGHT + 4;
            }
        }

        disableScissor();
    }

    private void drawAdBanner() {
        int bannerY = height - AD_BANNER_HEIGHT - 8;
        FontUtils.getFont("sf", 18).drawCenteredString(AD_TEXT, width / 2, bannerY + AD_BANNER_HEIGHT / 2 - 4, ColorManager.getEuphoriaAccent().getRGB());
    }

    public void loadHead(String uuid) {
        if (uuid == null || uuid.isEmpty()) return;
        if (headCache.containsKey(uuid)) return;
        if (headLoading.getOrDefault(uuid, false)) return;
        if (headTries.getOrDefault(uuid, 0) > 5) return;

        headLoading.put(uuid, true);
        headTries.put(uuid, headTries.getOrDefault(uuid, 0) + 1);
        headCache.put(uuid, PLACEHOLDER_HEAD);

        new Thread(() -> {
            try {
                URI uri = URI.create("https://mc-heads.net/avatar/" + uuid);
                URLConnection connection = uri.toURL().openConnection();
                connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                connection.setRequestProperty("Accept", "image/png");
                BufferedImage image = ImageIO.read(connection.getInputStream());
                if (image == null) throw new IOException("Failed to read image");
                mc.addScheduledTask(() -> {
                    DynamicTexture texture = new DynamicTexture(image);
                    ResourceLocation head = mc.getTextureManager().getDynamicTextureLocation("HEAD-" + uuid, texture);
                    headCache.put(uuid, head);
                    headLoading.put(uuid, false);
                });
            } catch (IOException e) {
                e.printStackTrace();
                headLoading.put(uuid, false);
            }
        }).start();
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        apiKeyBox.mouseClicked(mouseX, mouseY, mouseButton);
        username.mouseClicked(mouseX, mouseY, mouseButton);
        password.mouseClicked(mouseX, mouseY, mouseButton);

        if (mouseButton == 0) {
            if (connectButton != null && connectButton.isHovered(mouseX, mouseY)) {
                connectButton.mouseClicked();
            }

            for (MenuButton buyBtn : buyButtons) {
                if (buyBtn.isHovered(mouseX, mouseY)) {
                    buyBtn.mouseClicked();
                    break;
                }
            }

            MenuButton[] btns = {btnMicrosoft, btnCookie, btnCracked};
            for (MenuButton btn : btns) {
                if (btn.isHovered(mouseX, mouseY)) {
                    btn.mouseClicked();
                    break;
                }
            }

            if (mouseX >= 0 && mouseX <= SIDE_PANEL_WIDTH && mouseY >= 8) {
                int relY = mouseY - 8;
                int clickedIndex = scrollOffset + relY / ENTRY_HEIGHT;
                if (clickedIndex < alts.size() && relY >= 0) {
                    if (selectedAlts.contains(clickedIndex)) {
                        selectedAlts.remove((Integer) clickedIndex);
                    } else {
                        if (!GuiScreen.isCtrlKeyDown()) selectedAlts.clear();
                        selectedAlts.add(clickedIndex);
                    }
                    loginWithAlt(alts.get(clickedIndex));
                }
            }
        }
        else if (mouseButton == 1) {
            if (mouseX >= 0 && mouseX <= SIDE_PANEL_WIDTH && mouseY >= 8) {
                int relY = mouseY - 8;
                int clickedIndex = scrollOffset + relY / ENTRY_HEIGHT;
                if (clickedIndex >= 0 && clickedIndex < alts.size() && relY >= 0) {
                    alts.remove(clickedIndex);
                    selectedAlts.clear();
                    saveAltsToFile();
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = org.lwjgl.input.Mouse.getDWheel();
        if (wheel != 0) {
            int maxScroll = Math.max(0, alts.size() - (height - 34) / ENTRY_HEIGHT);
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset + (wheel > 0 ? -1 : 1)));
        }
    }

    private void loginWithAlt(String alt) {
        if (alt.startsWith("cracked|")) {
            SessionChanger.getInstance().setUserOffline(alt.split("\\|")[1]);
        } else if (alt.startsWith("microsoftOAuth|")) {
            String user = alt.split("\\|")[1];
            String refreshToken = loadRefreshToken(user);
            if (refreshToken != null) {
                MicrosoftOAuthTranslation.LoginData login = MicrosoftOAuthTranslation.login(refreshToken);
                mc.setSession(new Session(login.username, login.uuid, login.mcToken, "microsoft"));
            }
        }
    }

    private void handleCrackedLogin(String loginUsername) {
        if (isLoggingIn || loginUsername.isEmpty()) return;
        isLoggingIn = true;
        mc.setSession(new Session(loginUsername, loginUsername, "0", "legacy"));
        saveCrackedToFile(loginUsername);
        statusString = "Logged in as " + loginUsername;
        isLoggingIn = false;
    }

    private void handleCookieLogin() {
        if (isLoggingIn) return;
        isLoggingIn = true;
        statusString = "Select cookie file...";

        new Thread(() -> {
            try {
                FileDialog dialog = new FileDialog((Frame) null, "Select Cookie File");
                dialog.setMode(FileDialog.LOAD);
                dialog.setVisible(true);
                if (dialog.getFile() == null) {
                    mc.addScheduledTask(() -> { statusString = "Selection canceled"; isLoggingIn = false; });
                    dialog.dispose();
                    return;
                }
                String path = new File(dialog.getDirectory() + dialog.getFile()).getAbsolutePath();
                dialog.dispose();

                StringBuilder content = new StringBuilder();
                try (Scanner scanner = new Scanner(new FileReader(path))) {
                    while (scanner.hasNextLine()) {
                        content.append(scanner.nextLine()).append("\n");
                    }
                }

                String[] cookieString = content.toString().split("\n");
                if (cookieString.length == 0) {
                    mc.addScheduledTask(() -> { statusString = "Empty cookie file"; isLoggingIn = false; });
                    return;
                }

                mc.addScheduledTask(() -> statusString = "Authenticating cookies...");

                StringBuilder cookies = new StringBuilder();
                ArrayList<String> processed = new ArrayList<>();
                for (String cookie : cookieString) {
                    String[] split = cookie.split("\t");
                    if (split.length >= 7 && split[0].endsWith("login.live.com") && !processed.contains(split[5])) {
                        cookies.append(split[5]).append("=").append(split[6]).append("; ");
                        processed.add(split[5]);
                    }
                }

                if (cookies.length() == 0) {
                    mc.addScheduledTask(() -> { statusString = "No live.com cookies found"; isLoggingIn = false; });
                    return;
                }

                String cookieData = cookies.substring(0, cookies.length() - 2);

                HttpsURLConnection connection = (HttpsURLConnection) new URL("https://sisu.xboxlive.com/connect/XboxLive/?state=login&cobrandId=8058f65d-ce06-4c30-9559-473c9275a65d&tid=896928775&ru=https%3A%2F%2Fwww.minecraft.net%2Fen-us%2Flogin&aid=1142970254").openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
                connection.setInstanceFollowRedirects(false);
                connection.connect();

                String location = connection.getHeaderField("Location");
                if (location == null) {
                    mc.addScheduledTask(() -> { statusString = "Cookie error: Redirect 1 failed"; isLoggingIn = false; });
                    return;
                }
                location = location.replaceAll(" ", "%20");

                connection = (HttpsURLConnection) new URL(location).openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Cookie", cookieData);
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
                connection.setInstanceFollowRedirects(false);
                connection.connect();

                String location2 = connection.getHeaderField("Location");
                if (location2 == null) {
                    mc.addScheduledTask(() -> { statusString = "Cookie error: Redirect 2 failed"; isLoggingIn = false; });
                    return;
                }

                connection = (HttpsURLConnection) new URL(location2).openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Cookie", cookieData);
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
                connection.setInstanceFollowRedirects(false);
                connection.connect();

                String location3 = connection.getHeaderField("Location");
                if (location3 == null || !location3.contains("accessToken=")) {
                    mc.addScheduledTask(() -> { statusString = "Invalid credentials or missing Token"; isLoggingIn = false; });
                    return;
                }
                String accessToken = location3.split("accessToken=")[1];

                String decoded = new String(Base64.getDecoder().decode(accessToken), StandardCharsets.UTF_8).split("\"rp://api.minecraftservices.com/\",")[1];
                String token = decoded.split("\"Token\":\"")[1].split("\"")[0];
                String uhs = decoded.split(Pattern.quote("{\"DisplayClaims\":{\"xui\":[{\"uhs\":\""))[1].split("\"")[0];

                String xbl = "XBL3.0 x=" + uhs + ";" + token;

                URL mcAuthUrl = new URL("https://api.minecraftservices.com/authentication/login_with_xbox");
                HttpURLConnection mcConn = (HttpURLConnection) mcAuthUrl.openConnection();
                mcConn.setRequestMethod("POST");
                mcConn.setRequestProperty("Content-Type", "application/json");
                mcConn.setDoOutput(true);
                String body = "{\"identityToken\":\"" + xbl + "\",\"ensureLegacyEnabled\":true}";
                try (OutputStream os = mcConn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }

                StringBuilder mcRespStr = new StringBuilder();
                try (Scanner resScan = new Scanner(mcConn.getInputStream(), "UTF-8")) {
                    while (resScan.hasNextLine()) mcRespStr.append(resScan.nextLine());
                }
                JsonObject mcRes = new JsonParser().parse(mcRespStr.toString()).getAsJsonObject();
                String mcToken = mcRes.get("access_token").getAsString();

                URL profUrl = new URL("https://api.minecraftservices.com/minecraft/profile");
                HttpURLConnection profConn = (HttpURLConnection) profUrl.openConnection();
                profConn.setRequestMethod("GET");
                profConn.setRequestProperty("Authorization", "Bearer " + mcToken);

                StringBuilder profRespStr = new StringBuilder();
                try (Scanner profScan = new Scanner(profConn.getInputStream(), "UTF-8")) {
                    while (profScan.hasNextLine()) profRespStr.append(profScan.nextLine());
                }
                JsonObject profileRes = new JsonParser().parse(profRespStr.toString()).getAsJsonObject();

                String profileName = profileRes.get("name").getAsString();
                String profileId = profileRes.get("id").getAsString();

                mc.addScheduledTask(() -> {
                    mc.setSession(new Session(profileName, profileId, mcToken, "mojang"));
                    saveCookieAltToFile(profileName);
                    statusString = "Logged in via Cookie as " + profileName;
                    isLoggingIn = false;
                });

            } catch (Exception e) {
                e.printStackTrace();
                mc.addScheduledTask(() -> {
                    statusString = "Cookie Auth Failed";
                    isLoggingIn = false;
                });
            }
        }, "Cookie Auth Worker").start();
    }

    private void handleOAuthLogin() {
        if (isLoggingIn) return;
        isLoggingIn = true;
        statusString = "Awaiting Microsoft login...";
        MicrosoftOAuthTranslation.getRefreshToken(refreshToken -> {
            try {
                if (refreshToken != null) {
                    MicrosoftOAuthTranslation.LoginData login = MicrosoftOAuthTranslation.login(refreshToken);
                    if (login.isGood()) {
                        mc.setSession(new Session(login.username, login.uuid, login.mcToken, "microsoft"));
                        saveOAuthAltToFile(login.username, login.newRefreshToken);
                        statusString = "Logged in as " + login.username;
                    } else {
                        statusString = "Microsoft login failed";
                    }
                } else {
                    statusString = "Failed to get refresh token";
                }
            } finally {
                isLoggingIn = false;
            }
        });
    }

    private void saveCrackedToFile(String sessionUsername) {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File file = new File(dir, "alts.txt");
        try (FileWriter fw = new FileWriter(file, true); PrintWriter out = new PrintWriter(fw)) {
            out.println("cracked|" + sessionUsername);
            alts.add("cracked|" + sessionUsername);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveCookieAltToFile(String name) {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File file = new File(dir, "alts.txt");
        try (FileWriter fw = new FileWriter(file, true); PrintWriter out = new PrintWriter(fw)) {
            out.println("cookie|" + name);
            alts.add("cookie|" + name);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveOAuthAltToFile(String uname, String refreshToken) {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File altsFile = new File(dir, "alts.txt");
        if (!dir.exists()) dir.mkdirs();
        try (FileWriter fw = new FileWriter(altsFile, true); PrintWriter out = new PrintWriter(fw)) {
            out.println("microsoftOAuth|" + uname);
            alts.add("microsoftOAuth|" + uname);
        } catch (IOException e) {
            e.printStackTrace();
        }
        File tokensFile = new File(dir, "tokens.txt");
        try (FileWriter fw = new FileWriter(tokensFile, true); PrintWriter out = new PrintWriter(fw)) {
            out.println(uname + "|" + TokenEncryption.encrypt(refreshToken));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String loadRefreshToken(String uname) {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "Euphoria");
        File file = new File(dir, "tokens.txt");
        if (!file.exists()) return null;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2 && parts[0].equals(uname)) return TokenEncryption.decrypt(parts[1]);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void enableScissor(int x, int y, int w, int h) {
        ScaledResolution sr = new ScaledResolution(mc);
        int scale = sr.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, (sr.getScaledHeight() - y - h) * scale, w * scale, h * scale);
    }

    private void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static String generateRandomString() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 4; i++) result.append(LETTERS.charAt(RANDOM_SOURCE.nextInt(LETTERS.length())));
        for (int i = 0; i < 4; i++) result.append(NUMBERS.charAt(RANDOM_SOURCE.nextInt(NUMBERS.length())));
        return result.toString();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        apiKeyBox.keyTyped(typedChar, keyCode);
        username.keyTyped(typedChar, keyCode);
        password.keyTyped(typedChar, keyCode);

        if (apiKeyBox.isFocused() || username.isFocused() || password.isFocused()) {
            return;
        }

        if (GuiScreen.isAltKeyDown() && keyCode == Keyboard.KEY_A) {
            selectedAlts.clear();
            for (int i = 0; i < alts.size(); i++) selectedAlts.add(i);
            return;
        }

        if (GuiScreen.isAltKeyDown() && keyCode == Keyboard.KEY_BACK) {
            if (!selectedAlts.isEmpty()) {
                selectedAlts.sort((a, b) -> b - a);
                for (int index : selectedAlts) {
                    if (index >= 0 && index < alts.size()) alts.remove(index);
                }
                selectedAlts.clear();
                saveAltsToFile();
            }
            return;
        }

        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}