package com.hznu.sokoban;

import android.content.Context;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 埋点：EV01-EV09 写入本地 CSV（App 外部文件目录，无需权限），并在内存累计供看板。
 * 每次调用写一行 timestamp,event,level_id,params。
 */
public class EventLogger {

    private final File csvFile;
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);

    // 内存累计（看板用）
    public final Map<String, Integer> startsByLevel = new ConcurrentHashMap<>();
    public final Map<String, Integer> completesByLevel = new ConcurrentHashMap<>();
    public final Map<String, Integer> undosByLevel = new ConcurrentHashMap<>();
    public final Map<String, Integer> exitsByLevel = new ConcurrentHashMap<>();
    public int sessionCount = 0;

    public EventLogger(Context ctx) {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) dir = ctx.getFilesDir();
        csvFile = new File(dir, "events.csv");
        if (!csvFile.exists()) {
            writeRaw("timestamp,event,level_id,params");
        }
    }

    public void log(String event, String levelId, String params) {
        // v1.4：level_id 列保留 L10/L20 等稳定 ID 防混淆；params 追加「第X章第Y关」位置，
        // 这样后台既能按 L 编号关联历史数据，也能读出章节内重号后的真实位置。
        String enriched = params;
        if (levelId != null && levelId.startsWith("L")) {
            String pos = Levels.chapterLabel(levelId);
            if (!"-".equals(pos)) enriched = "pos=" + pos + "," + params;
        }
        writeRaw(fmt.format(new Date()) + "," + event + "," + levelId + "," + enriched);
        switch (event) {
            case "level_start":
                inc(startsByLevel, levelId);
                break;
            case "level_complete":
                inc(completesByLevel, levelId);
                break;
            case "undo":
                inc(undosByLevel, levelId);
                break;
            case "level_exit":
                inc(exitsByLevel, levelId);
                break;
            case "session":
                sessionCount++;
                break;
            default:
                break;
        }
    }

    private void inc(Map<String, Integer> map, String key) {
        Integer v = map.get(key);
        map.put(key, v == null ? 1 : v + 1);
    }

    private void writeRaw(String line) {
        try (FileWriter fw = new FileWriter(csvFile, true)) {
            fw.write(line);
            fw.write('\n');
        } catch (IOException ignored) {
            // 埋点失败不影响游戏
        }
    }

    /** 导出全部 CSV 文本（D3 复制到 data/events.csv 作为证据） */
    public String dumpCsv() {
        StringBuilder sb = new StringBuilder();
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(csvFile))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
        } catch (IOException ignored) {
        }
        return sb.toString();
    }

    public File getCsvFile() {
        return csvFile;
    }

    /**
     * 从 CSV 重建内存统计。
     * 看板是独立 Activity，new EventLogger() 得到的是空内存；CSV 是唯一事实来源，
     * 重建后看板数字与日志一致（修复 R5：看板数字与 CSV 不一致）。
     */
    public void rebuildFromCsv() {
        startsByLevel.clear();
        completesByLevel.clear();
        undosByLevel.clear();
        exitsByLevel.clear();
        sessionCount = 0;
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(csvFile))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                String[] p = line.split(",", 4);
                if (p.length < 2) continue;
                String event = p[1];
                String levelId = p.length > 2 ? p[2] : "-";
                switch (event) {
                    case "level_start": inc(startsByLevel, levelId); break;
                    case "level_complete": inc(completesByLevel, levelId); break;
                    case "undo": inc(undosByLevel, levelId); break;
                    case "level_exit": inc(exitsByLevel, levelId); break;
                    case "session": sessionCount++; break;
                    default: break;
                }
            }
        } catch (IOException ignored) {
        }
    }

    /** 关卡通过率（%） */
    public Map<String, Integer> passRate() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String id : startsByLevel.keySet()) {
            int s = startsByLevel.get(id);
            int c = completesByLevel.getOrDefault(id, 0);
            out.put(id, s == 0 ? 0 : (c * 100 / s));
        }
        return out;
    }

    /** 平均每关撤销数（挫败指数） */
    public Map<String, Integer> avgUndos() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String id : startsByLevel.keySet()) {
            int s = startsByLevel.get(id);
            int u = undosByLevel.getOrDefault(id, 0);
            out.put(id, s == 0 ? 0 : (u / s));
        }
        return out;
    }
}
