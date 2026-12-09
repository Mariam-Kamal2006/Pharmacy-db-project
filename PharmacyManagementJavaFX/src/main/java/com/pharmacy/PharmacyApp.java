package com.pharmacy;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class PharmacyApp extends Application {

    enum Kind { TEXT, NUMBER, DATE, FK }

    static class Option {
        final String id, label;
        Option(String id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    static class Field {
        final String name, label, lovSql;
        final Kind kind;
        Field(String name, String label, Kind kind) { this(name, label, kind, null); }
        Field(String name, String label, Kind kind, String lovSql) {
            this.name = name; this.label = label; this.kind = kind; this.lovSql = lovSql;
        }
    }

    static class TableConfig {
        final String table, pk;
        final List<Field> fields;
        TableConfig(String table, String pk, Field... fields) {
            this.table = table; this.pk = pk; this.fields = List.of(fields);
        }
    }

    private static final String CATEGORY_LOV =
        "SELECT category_id, category_name FROM category ORDER BY category_name";
    private static final String MEDICINE_LOV =
        "SELECT medicine_id, medicine_name FROM medicine ORDER BY medicine_name";
    private static final String SUPPLIER_LOV =
        "SELECT supplier_id, supplier_name FROM supplier ORDER BY supplier_name";
    private static final String PURCHASE_LOV =
        "SELECT purchase_id, TO_CHAR(purchase_date,'YYYY-MM-DD') FROM purchase ORDER BY purchase_id";
    private static final String CUSTOMER_LOV =
        "SELECT customer_id, customer_name FROM customer ORDER BY customer_name";
    private static final String EMPLOYEE_LOV =
        "SELECT employee_id, employee_name FROM employee ORDER BY employee_name";
    private static final String SALE_LOV =
        "SELECT sale_id, TO_CHAR(sale_date,'YYYY-MM-DD') FROM sale ORDER BY sale_id";

    private final List<TableConfig> configs = List.of(
        new TableConfig("CATEGORY", "CATEGORY_ID",
            new Field("CATEGORY_ID","Category ID",Kind.NUMBER),
            new Field("CATEGORY_NAME","Category Name",Kind.TEXT)),
        new TableConfig("MEDICINE", "MEDICINE_ID",
            new Field("MEDICINE_ID","Medicine ID",Kind.NUMBER),
            new Field("PRICE","Price",Kind.NUMBER),
            new Field("MEDICINE_NAME","Medicine Name",Kind.TEXT),
            new Field("CATEGORY_ID","Category",Kind.FK,CATEGORY_LOV),
            new Field("STOCK_QUANTITY","Stock Quantity",Kind.NUMBER)),
        new TableConfig("SUPPLIER", "SUPPLIER_ID",
            new Field("SUPPLIER_ID","Supplier ID",Kind.NUMBER),
            new Field("PHONE","Phone",Kind.TEXT),
            new Field("SUPPLIER_NAME","Supplier Name",Kind.TEXT),
            new Field("ADDRESS","Address",Kind.TEXT)),
        new TableConfig("PURCHASE", "PURCHASE_ID",
            new Field("PURCHASE_ID","Purchase ID",Kind.NUMBER),
            new Field("PURCHASE_DATE","Purchase Date (YYYY-MM-DD)",Kind.DATE),
            new Field("SUPPLIER_ID","Supplier",Kind.FK,SUPPLIER_LOV)),
        new TableConfig("PURCHASE_DETAILS", "PURCHASE_DETAILS_ID",
            new Field("PURCHASE_DETAILS_ID","Purchase Details ID",Kind.NUMBER),
            new Field("PURCHASE_ID","Purchase",Kind.FK,PURCHASE_LOV),
            new Field("QUANTITY","Quantity",Kind.NUMBER),
            new Field("MEDICINE_ID","Medicine",Kind.FK,MEDICINE_LOV),
            new Field("EXPIRY_DATE","Expiry Date (YYYY-MM-DD)",Kind.DATE),
            new Field("UNIT_COST","Unit Cost",Kind.NUMBER)),
        new TableConfig("CUSTOMER", "CUSTOMER_ID",
            new Field("CUSTOMER_ID","Customer ID",Kind.NUMBER),
            new Field("PHONE","Phone",Kind.TEXT),
            new Field("CUSTOMER_NAME","Customer Name",Kind.TEXT),
            new Field("ADDRESS","Address",Kind.TEXT)),
        new TableConfig("EMPLOYEE", "EMPLOYEE_ID",
            new Field("EMPLOYEE_ID","Employee ID",Kind.NUMBER),
            new Field("EMPLOYEE_NAME","Employee Name",Kind.TEXT),
            new Field("JOB_TITLE","Job Title",Kind.TEXT),
            new Field("HIRE_DATE","Hire Date (YYYY-MM-DD)",Kind.DATE),
            new Field("SALARY","Salary",Kind.NUMBER)),
        new TableConfig("SALE", "SALE_ID",
            new Field("SALE_ID","Sale ID",Kind.NUMBER),
            new Field("SALE_DATE","Sale Date (YYYY-MM-DD)",Kind.DATE),
            new Field("CUSTOMER_ID","Customer",Kind.FK,CUSTOMER_LOV),
            new Field("EMPLOYEE_ID","Employee",Kind.FK,EMPLOYEE_LOV)),
        new TableConfig("SALE_DETAILS", "SALE_DETAILS_ID",
            new Field("SALE_DETAILS_ID","Sale Details ID",Kind.NUMBER),
            new Field("MEDICINE_ID","Medicine",Kind.FK,MEDICINE_LOV),
            new Field("SALE_ID","Sale",Kind.FK,SALE_LOV),
            new Field("UNIT_PRICE","Unit Price",Kind.NUMBER),
            new Field("QUANTITY","Quantity",Kind.NUMBER))
    );

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();
        tabs.getTabs().add(makeDashboardTab());
        for (TableConfig config : configs) tabs.getTabs().add(makeCrudTab(config));

        tabs.getTabs().add(makeReportTab("Sales Report",
            "SELECT S.SALE_ID, S.SALE_DATE, C.CUSTOMER_NAME, E.EMPLOYEE_NAME, " +
            "SUM(SD.QUANTITY * SD.UNIT_PRICE) AS INVOICE_TOTAL " +
            "FROM SALE S JOIN CUSTOMER C ON S.CUSTOMER_ID=C.CUSTOMER_ID " +
            "JOIN EMPLOYEE E ON S.EMPLOYEE_ID=E.EMPLOYEE_ID " +
            "JOIN SALE_DETAILS SD ON S.SALE_ID=SD.SALE_ID " +
            "GROUP BY S.SALE_ID,S.SALE_DATE,C.CUSTOMER_NAME,E.EMPLOYEE_NAME " +
            "ORDER BY S.SALE_DATE"));

        tabs.getTabs().add(makeReportTab("Purchase Report",
            "SELECT P.PURCHASE_ID, P.PURCHASE_DATE, SP.SUPPLIER_NAME, " +
            "SUM(PD.QUANTITY) AS TOTAL_QUANTITY, " +
            "SUM(PD.QUANTITY * PD.UNIT_COST) AS TOTAL_COST " +
            "FROM PURCHASE P JOIN SUPPLIER SP ON P.SUPPLIER_ID=SP.SUPPLIER_ID " +
            "JOIN PURCHASE_DETAILS PD ON P.PURCHASE_ID=PD.PURCHASE_ID " +
            "GROUP BY P.PURCHASE_ID,P.PURCHASE_DATE,SP.SUPPLIER_NAME " +
            "ORDER BY P.PURCHASE_DATE"));

        Scene scene = new Scene(tabs, 1180, 760);
        stage.setTitle("Pharmacy Management System");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    private Tab makeDashboardTab() {
        VBox box = new VBox(14);
        box.setPadding(new Insets(28));
        Label title = new Label("PHARMACY MANAGEMENT SYSTEM");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #183B56;");
        Label subtitle = new Label("JavaFX + JDBC + Oracle Database");
        Button test = new Button("Test Oracle Connection");
        Label status = new Label("Connection not tested yet.");
        test.setOnAction(e -> {
            try (Connection ignored = DBConnection.getConnection()) {
                status.setText("Connected successfully to Oracle Database.");
            } catch (SQLException ex) {
                status.setText("Connection failed: " + ex.getMessage());
            }
        });
        box.getChildren().addAll(title, subtitle, new Separator(), test, status,
            new Label("Open a table tab to insert, update, delete, search and navigate records."));
        return new Tab("Dashboard", box);
    }

    private Tab makeCrudTab(TableConfig config) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(12));
        Label heading = new Label(config.table + " MANAGEMENT");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Map<String, Control> formControls = new LinkedHashMap<>();
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(9);

        int row = 0;
        for (Field field : config.fields) {
            Control control;
            if (field.kind == Kind.FK) {
                ComboBox<Option> combo = new ComboBox<>();
                combo.setMaxWidth(Double.MAX_VALUE);
                loadLov(field, combo);
                control = combo;
            } else {
                TextField text = new TextField();
                text.setPromptText(field.kind == Kind.DATE ? "YYYY-MM-DD" : field.label);
                if (field.name.equals(config.pk)) {
                    text.setDisable(true);
                    text.setPromptText("Generated by database trigger");
                }
                control = text;
            }
            formControls.put(field.name, control);
            form.add(new Label(field.label + ":"), 0, row);
            form.add(control, 1, row++);
        }

        TableView<ObservableList<String>> table = createTable(config);
        Button insert = new Button("Insert");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        Button clear = new Button("Clear");
        Button refresh = new Button("Refresh");
        Button first = new Button("|< First");
        Button back = new Button("< Back");
        Button next = new Button("Next >");
        Button last = new Button("Last >|");

        insert.setOnAction(e -> insertRecord(config, formControls, table));
        update.setOnAction(e -> updateRecord(config, formControls, table));
        delete.setOnAction(e -> deleteRecord(config, formControls, table));
        clear.setOnAction(e -> clearForm(config, formControls));
        refresh.setOnAction(e -> loadTable(config, table));
        first.setOnAction(e -> navigate(table, 0));
        back.setOnAction(e -> navigate(table, table.getSelectionModel().getSelectedIndex() - 1));
        next.setOnAction(e -> navigate(table, table.getSelectionModel().getSelectedIndex() + 1));
        last.setOnAction(e -> navigate(table, table.getItems().size() - 1));

        HBox actions = new HBox(8, insert, update, delete, clear, refresh);
        HBox navigation = new HBox(8, first, back, next, last);
        VBox left = new VBox(10, form, actions, navigation);
        left.setPadding(new Insets(10));
        left.setPrefWidth(370);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldRow, newRow) -> {
            if (newRow != null) fillForm(config, newRow, formControls);
        });

        SplitPane split = new SplitPane(left, table);
        split.setDividerPositions(0.36);
        root.getChildren().addAll(heading, split);
        VBox.setVgrow(split, Priority.ALWAYS);

        Tab tab = new Tab(config.table, root);
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                reloadLovs(config, formControls);
                loadTable(config, table);
            }
        });
        return tab;
    }

    private TableView<ObservableList<String>> createTable(TableConfig config) {
        TableView<ObservableList<String>> table = new TableView<>();
        for (int i = 0; i < config.fields.size(); i++) {
            final int index = i;
            TableColumn<ObservableList<String>, String> column =
                new TableColumn<>(config.fields.get(i).name);
            column.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().get(index)));
            table.getColumns().add(column);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private void loadLov(Field field, ComboBox<Option> combo) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(field.lovSql)) {
            List<Option> options = new ArrayList<>();
            while (rs.next()) options.add(new Option(rs.getString(1), rs.getString(2)));
            combo.setItems(FXCollections.observableArrayList(options));
            combo.setPromptText("Select " + field.label);
        } catch (SQLException ex) {
            combo.setPromptText("LOV load failed; check connection");
        }
    }

    private void reloadLovs(TableConfig config, Map<String, Control> controls) {
        for (Field field : config.fields) {
            if (field.kind == Kind.FK) {
                @SuppressWarnings("unchecked")
                ComboBox<Option> combo = (ComboBox<Option>) controls.get(field.name);
                loadLov(field, combo);
            }
        }
    }

    private void loadTable(TableConfig config, TableView<ObservableList<String>> table) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(selectSql(config))) {
            ObservableList<ObservableList<String>> rows = FXCollections.observableArrayList();
            while (rs.next()) {
                ObservableList<String> values = FXCollections.observableArrayList();
                for (Field field : config.fields) {
                    Object value = rs.getObject(field.name);
                    values.add(value == null ? "" : value.toString());
                }
                rows.add(values);
            }
            table.setItems(rows);
        } catch (SQLException ex) {
            showError("Load " + config.table, ex);
        }
    }

    private String selectSql(TableConfig config) {
        StringJoiner columns = new StringJoiner(", ");
        for (Field field : config.fields) columns.add(field.name);
        return "SELECT " + columns + " FROM " + config.table + " ORDER BY " + config.pk;
    }

    private void insertRecord(TableConfig config, Map<String, Control> controls,
                              TableView<ObservableList<String>> table) {
        try (Connection con = DBConnection.getConnection()) {
            StringJoiner columns = new StringJoiner(", ");
            StringJoiner marks = new StringJoiner(", ");
            for (Field field : config.fields) {
                columns.add(field.name);
                marks.add("?");
            }
            String sql = "INSERT INTO " + config.table + " (" + columns + ") VALUES (" + marks + ")";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                bindFormValues(ps, config, controls, false);
                ps.executeUpdate();
            }
            loadTable(config, table);
            clearForm(config, controls);
            info("Record inserted successfully.");
        } catch (Exception ex) {
            showError("Insert " + config.table, ex);
        }
    }

    private void updateRecord(TableConfig config, Map<String, Control> controls,
                              TableView<ObservableList<String>> table) {
        ObservableList<String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { info("Select a record first."); return; }
        try (Connection con = DBConnection.getConnection()) {
            StringJoiner assignments = new StringJoiner(", ");
            for (Field field : config.fields)
                if (!field.name.equals(config.pk)) assignments.add(field.name + "=?");
            String sql = "UPDATE " + config.table + " SET " + assignments +
                         " WHERE " + config.pk + "=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                bindFormValues(ps, config, controls, true);
                ps.setBigDecimal(config.fields.size(), new BigDecimal(selected.get(0)));
                ps.executeUpdate();
            }
            loadTable(config, table);
            info("Record updated successfully.");
        } catch (Exception ex) {
            showError("Update " + config.table, ex);
        }
    }

    private void deleteRecord(TableConfig config, Map<String, Control> controls,
                              TableView<ObservableList<String>> table) {
        ObservableList<String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { info("Select a record first."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete selected record from " + config.table + "?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM " + config.table + " WHERE " + config.pk + "=?")) {
            ps.setBigDecimal(1, new BigDecimal(selected.get(0)));
            ps.executeUpdate();
            loadTable(config, table);
            clearForm(config, controls);
            info("Record deleted successfully.");
        } catch (Exception ex) {
            showError("Delete " + config.table, ex);
        }
    }

    private void bindFormValues(PreparedStatement ps, TableConfig config,
                                Map<String, Control> controls, boolean updating) throws Exception {
        int parameter = 1;
        for (Field field : config.fields) {
            if (updating && field.name.equals(config.pk)) continue;
            Control control = controls.get(field.name);
            if (field.kind == Kind.FK) {
                @SuppressWarnings("unchecked")
                ComboBox<Option> combo = (ComboBox<Option>) control;
                Option option = combo.getValue();
                if (option == null) ps.setNull(parameter++, Types.NUMERIC);
                else ps.setBigDecimal(parameter++, new BigDecimal(option.id));
            } else {
                String value = ((TextField) control).getText().trim();
                if (field.kind == Kind.NUMBER) {
                    if (value.isEmpty()) ps.setNull(parameter++, Types.NUMERIC);
                    else ps.setBigDecimal(parameter++, new BigDecimal(value));
                } else if (field.kind == Kind.DATE) {
                    if (value.isEmpty()) ps.setNull(parameter++, Types.DATE);
                    else ps.setDate(parameter++, java.sql.Date.valueOf(value));
                } else {
                    if (value.isEmpty()) ps.setNull(parameter++, Types.VARCHAR);
                    else ps.setString(parameter++, value);
                }
            }
        }
    }

    private void fillForm(TableConfig config, ObservableList<String> row,
                          Map<String, Control> controls) {
        for (int i = 0; i < config.fields.size(); i++) {
            Field field = config.fields.get(i);
            String value = row.get(i);
            Control control = controls.get(field.name);
            if (field.kind == Kind.FK) {
                @SuppressWarnings("unchecked")
                ComboBox<Option> combo = (ComboBox<Option>) control;
                for (Option option : combo.getItems()) {
                    if (option.id.equals(value)) { combo.setValue(option); break; }
                }
            } else {
                ((TextField) control).setText(value);
            }
        }
    }

    private void clearForm(TableConfig config, Map<String, Control> controls) {
        for (Field field : config.fields) {
            Control control = controls.get(field.name);
            if (control instanceof TextField text) text.clear();
            else if (control instanceof ComboBox<?> combo) combo.getSelectionModel().clearSelection();
        }
    }

    private void navigate(TableView<ObservableList<String>> table, int index) {
        if (table.getItems() == null || table.getItems().isEmpty()) return;
        int safe = Math.max(0, Math.min(index, table.getItems().size() - 1));
        table.getSelectionModel().select(safe);
        table.scrollTo(safe);
    }

    private Tab makeReportTab(String title, String sql) {
        TableView<ObservableList<String>> reportTable = new TableView<>();
        Button refresh = new Button("Refresh Report");
        Label status = new Label("Report data from Oracle Database.");
        refresh.setOnAction(e -> loadReport(sql, reportTable, status));
        VBox box = new VBox(10, new Label(title), refresh, status, reportTable);
        box.setPadding(new Insets(14));
        VBox.setVgrow(reportTable, Priority.ALWAYS);
        Tab tab = new Tab(title, box);
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) loadReport(sql, reportTable, status);
        });
        return tab;
    }

    private void loadReport(String sql, TableView<ObservableList<String>> table, Label status) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            table.getColumns().clear();
            int count = md.getColumnCount();
            for (int i = 1; i <= count; i++) {
                final int index = i - 1;
                TableColumn<ObservableList<String>, String> column =
                    new TableColumn<>(md.getColumnLabel(i));
                column.setCellValueFactory(data ->
                    new ReadOnlyStringWrapper(data.getValue().get(index)));
                table.getColumns().add(column);
            }
            ObservableList<ObservableList<String>> rows = FXCollections.observableArrayList();
            while (rs.next()) {
                ObservableList<String> values = FXCollections.observableArrayList();
                for (int i = 1; i <= count; i++) {
                    Object value = rs.getObject(i);
                    values.add(value == null ? "" : value.toString());
                }
                rows.add(values);
            }
            table.setItems(rows);
            status.setText("Rows returned: " + rows.size());
        } catch (SQLException ex) {
            status.setText("Report error: " + ex.getMessage());
        }
    }

    private void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).showAndWait();
    }

    private void showError(String title, Exception ex) {
        new Alert(Alert.AlertType.ERROR, title + ":\n" + ex.getMessage(), ButtonType.OK).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
