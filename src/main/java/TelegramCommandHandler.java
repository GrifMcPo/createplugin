import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.*;

public class TelegramCommandHandler extends JavaPlugin implements Listener {

    private Connection dbConnection;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        connectToDatabase();
        getLogger().info("✅ TelegramCommandHandler включен!");
    }

    @Override
    public void onDisable() {
        try {
            if (dbConnection != null && !dbConnection.isClosed()) {
                dbConnection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        getLogger().info("❌ TelegramCommandHandler выключен.");
    }

    private void connectToDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            dbConnection = DriverManager.getConnection("jdbc:sqlite:plugins/ZTelegram/ztelegram.db");
            getLogger().info("✅ Подключение к базе данных ZTelegram установлено.");
        } catch (ClassNotFoundException | SQLException e) {
            getLogger().warning("❌ Не удалось подключиться к базе данных ZTelegram.");
            e.printStackTrace();
        }
    }

    private String getMinecraftNameByTelegramId(long telegramId) {
        String query = "SELECT player_name FROM registrations WHERE telegram_id = ?";
        try (PreparedStatement stmt = dbConnection.prepareStatement(query)) {
            stmt.setLong(1, telegramId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("player_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void executeCommandAsPlayer(String playerName, String command) {
        Player player = Bukkit.getPlayerExact(playerName);
        if (player != null && player.isOnline()) {
            Bukkit.dispatchCommand(player, command);
            getLogger().info("✅ Команда выполнена от имени игрока: " + playerName);
        } else {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            getLogger().info("⚠️ Игрок " + playerName + " оффлайн. Команда выполнена от консоли.");
        }
    }

    public void handleTelegramCommand(long telegramId, String command) {
        String playerName = getMinecraftNameByTelegramId(telegramId);
        if (playerName != null) {
            executeCommandAsPlayer(playerName, command);
            getLogger().info("📤 Команда от Telegram ID " + telegramId + " выполнена от имени " + playerName);
        } else {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            getLogger().info("⚠️ Telegram ID " + telegramId + " не зарегистрирован. Команда выполнена от консоли.");
        }
    }
}
