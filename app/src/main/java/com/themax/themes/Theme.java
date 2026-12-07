package com.themax.themes;

import org.json.JSONException;
import org.json.JSONObject;

public class Theme {
    public String id, name, fileName, extension, size, author, version, description, accent, uri;
    public boolean installed;

    public Theme(String id, String name, String fileName, String extension, String size, String author, String version, String description, String accent, String uri, boolean installed) {
        this.id = id; this.name = name; this.fileName = fileName; this.extension = extension; this.size = size; this.author = author; this.version = version; this.description = description; this.accent = accent; this.uri = uri; this.installed = installed;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject(); o.put("id", id); o.put("name", name); o.put("fileName", fileName); o.put("extension", extension); o.put("size", size); o.put("author", author); o.put("version", version); o.put("description", description); o.put("accent", accent); o.put("uri", uri == null ? "" : uri); o.put("installed", installed); return o;
    }

    public static Theme fromJson(JSONObject o) throws JSONException {
        return new Theme(o.optString("id"), o.optString("name"), o.optString("fileName"), o.optString("extension"), o.optString("size"), o.optString("author"), o.optString("version"), o.optString("description"), o.optString("accent", "#B8F05A"), o.optString("uri"), o.optBoolean("installed"));
    }
}
