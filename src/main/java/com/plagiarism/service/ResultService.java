package com.plagiarism.service;

import com.plagiarism.db.DatabaseManager;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class ResultService {

    public DefaultTableModel getHistoryTableModel() throws SQLException {
        String[] cols = {"File 1","File 2","Jaccard","Cosine","Edit Dist","Overall","Verdict","Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        ResultSet rs = DatabaseManager.getInstance().getAllComparisons();
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("file1_name"),
                rs.getString("file2_name"),
                String.format("%.1f%%", rs.getDouble("jaccard_score") * 100),
                String.format("%.1f%%", rs.getDouble("cosine_score") * 100),
                String.format("%.1f%%", rs.getDouble("levenshtein_score") * 100),
                String.format("%.1f%%", rs.getDouble("overall_score") * 100),
                rs.getString("verdict"),
                rs.getTimestamp("compared_at").toString().substring(0, 16)
            });
        }
        return model;
    }
}