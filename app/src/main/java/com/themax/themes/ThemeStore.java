package com.themax.themes;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import java.util.ArrayList;
import java.util.List;

public class ThemeStore {
    private static final String PREF = "themax_library";
    private final SharedPreferences prefs;
    public ThemeStore(Context context) { prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE); seed(); }

    public List<Theme> all() {
        List<Theme> result = new ArrayList<>();
        try { JSONArray a = new JSONArray(prefs.getString("items", "[]")); for (int i = 0; i < a.length(); i++) result.add(Theme.fromJson(a.getJSONObject(i))); } catch (Exception ignored) {}
        return result;
    }
    public void add(Theme theme) { List<Theme> items = all(); for (int i = items.size() - 1; i >= 0; i--) if (items.get(i).fileName.equals(theme.fileName)) items.remove(i); items.add(0, theme); save(items); }
    public void remove(String id) { List<Theme> items = all(); for (int i = items.size() - 1; i >= 0; i--) if (items.get(i).id.equals(id)) items.remove(i); save(items); }
    public void markInstalled(String id) { List<Theme> items = all(); for (Theme t : items) if (t.id.equals(id)) t.installed = true; save(items); }
    public String installDirectory() { return prefs.getString("install_directory", ""); }
    public void setInstallDirectory(String uri) { prefs.edit().putString("install_directory", uri).apply(); }
    public void clearInstallDirectory() { prefs.edit().remove("install_directory").apply(); }
    private void save(List<Theme> items) { try { JSONArray a = new JSONArray(); for (Theme t : items) a.put(t.toJson()); prefs.edit().putString("items", a.toString()).apply(); } catch (Exception ignored) {} }
    private void seed() { if (prefs.contains("items")) return; List<Theme> items = new ArrayList<>(); items.add(new Theme("sample-aurora", "Aurora Mint", "aurora_mint.xth", "XTH", "12.8 MB", "TheMax Studio", "2.4", "ألوان باردة وتفاصيل مضيئة لواجهة أكثر هدوءًا.", "#B8F05A", "", true)); items.add(new Theme("sample-carbon", "Carbon Mono", "carbon_mono.zth", "ZTH", "8.4 MB", "Renns Project", "1.1", "أسود عميق وأيقونات حادة لعشاق المظهر الداكن.", "#F4A261", "", false)); items.add(new Theme("sample-sand", "Desert Lines", "desert_lines.xth", "XTH", "6.2 MB", "Noura Themes", "1.0", "درجات رملية وخطوط بسيطة مستوحاة من الغروب.", "#D9B08C", "", false)); save(items); }
}
