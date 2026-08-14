
package com.grabassets.fleet;

import io.agroal.api.AgroalDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@ApplicationScoped
public class EquipmentRepository {

    @Inject
    AgroalDataSource dataSource;

    public List<Equipment> findAll() {
        String sql = "SELECT id, category_id, asset_tag, name, make, model, " +
                     "serial_number, status, current_hours, purchase_cost, purchase_date " +
                     "FROM fleet.equipment WHERE deleted_at IS NULL ORDER BY name";
// database connection logic 
List<Equipment> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load equipment", e);
        }
        return results;
    }

public Equipment create(Equipment equipment) {
        String sql = "INSERT INTO fleet.equipment " +
                     "(category_id, asset_tag, name, make, model, serial_number, status, purchase_cost, purchase_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, equipment.categoryId);
            stmt.setString(2, equipment.assetTag);
            stmt.setString(3, equipment.name);
            stmt.setString(4, equipment.make);
            stmt.setString(5, equipment.model);
            stmt.setString(6, equipment.serialNumber);
            stmt.setString(7, equipment.status != null ? equipment.status : "active");
            stmt.setBigDecimal(8, equipment.purchaseCost);
            stmt.setObject(9, equipment.purchaseDate);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    equipment.id = rs.getObject("id", UUID.class);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create equipment", e);
        }
        return equipment;
    }
     private Equipment mapRow(ResultSet rs) throws SQLException {
        Equipment e = new Equipment();
        e.id = rs.getObject("id", UUID.class);
        e.categoryId = rs.getObject("category_id", UUID.class);
        e.assetTag = rs.getString("asset_tag");
        e.name = rs.getString("name");
        e.make = rs.getString("make");
        e.model = rs.getString("model");
        e.serialNumber = rs.getString("serial_number");
        e.status = rs.getString("status");
        e.currentHours = rs.getBigDecimal("current_hours");
        e.purchaseCost = rs.getBigDecimal("purchase_cost");
        Date purchaseDate = rs.getDate("purchase_date");
        e.purchaseDate = purchaseDate != null ? purchaseDate.toLocalDate() : null;
        return e;
    }
}