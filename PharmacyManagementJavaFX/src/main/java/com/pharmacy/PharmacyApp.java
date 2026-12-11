package com.pharmacy;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class PharmacyApp extends Application {

    // ================= THEME =================

    private final String navy = "#142D4E";
    private final String teal = "#159D9A";
    private final String background = "#F3F6FA";
    private final String white = "#FFFFFF";
    private final String textColor = "#26374A";

    private BorderPane mainLayout;
    private VBox sidebar;
    private StackPane contentArea;

    private final Map<String, Node> pages = new LinkedHashMap<>();
    private final Map<String, Runnable> pageLoaders = new HashMap<>();
    private final Map<String, Button> menuButtons = new HashMap<>();

    // ================= DATA CLASSES =================

    enum Kind { TEXT, NUMBER, DATE, FK }

    static class Option {
        final String id, label;

        Option(String id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    static class Field {
        final String name, label, lovSql;
        final Kind kind;

        Field(String name, String label, Kind kind) {
            this(name, label, kind, null);
        }

        Field(String name, String label, Kind kind, String lovSql) {
            this.name = name;
            this.label = label;
            this.kind = kind;
            this.lovSql = lovSql;
        }
    }

    static class TableConfig {
        final String table, pk;
        final List<Field> fields;

        TableConfig(String table, String pk, Field... fields) {
            this.table = table;
            this.pk = pk;
            this.fields = List.of(fields);
        }
    }

    // ================= LOV QUERIES =================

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

    // ================= TABLE CONFIGURATIONS =================

    private final List<TableConfig> configs = List.of(

        new TableConfig("CATEGORY", "CATEGORY_ID",
            new Field("CATEGORY_ID", "Category ID", Kind.NUMBER),
            new Field("CATEGORY_NAME", "Category Name", Kind.TEXT)
        ),

        new TableConfig("MEDICINE", "MEDICINE_ID",
            new Field("MEDICINE_ID", "Medicine ID", Kind.NUMBER),
            new Field("PRICE", "Price", Kind.NUMBER),
            new Field("MEDICINE_NAME", "Medicine Name", Kind.TEXT),
            new Field("CATEGORY_ID", "Category", Kind.FK, CATEGORY_LOV),
            new Field("STOCK_QUANTITY", "Stock Quantity", Kind.NUMBER)
        ),

        new TableConfig("SUPPLIER", "SUPPLIER_ID",
            new Field("SUPPLIER_ID", "Supplier ID", Kind.NUMBER),
            new Field("PHONE", "Phone", Kind.TEXT),
            new Field("SUPPLIER_NAME", "Supplier Name", Kind.TEXT),
            new Field("ADDRESS", "Address", Kind.TEXT)
        ),

        new TableConfig("PURCHASE", "PURCHASE_ID",
            new Field("PURCHASE_ID", "Purchase ID", Kind.NUMBER),
            new Field("PURCHASE_DATE", "Purchase Date (YYYY-MM-DD)", Kind.DATE),
            new Field("SUPPLIER_ID", "Supplier", Kind.FK, SUPPLIER_LOV)
        ),

        new TableConfig("PURCHASE_DETAILS", "PURCHASE_DETAILS_ID",
            new Field("PURCHASE_DETAILS_ID", "Purchase Details ID", Kind.NUMBER),
            new Field("PURCHASE_ID", "Purchase", Kind.FK, PURCHASE_LOV),
            new Field("QUANTITY", "Quantity", Kind.NUMBER),
            new Field("MEDICINE_ID", "Medicine", Kind.FK, MEDICINE_LOV),
            new Field("EXPIRY_DATE", "Expiry Date (YYYY-MM-DD)", Kind.DATE),
            new Field("UNIT_COST", "Unit Cost", Kind.NUMBER)
        ),

        new TableConfig("CUSTOMER", "CUSTOMER_ID",
            new Field("CUSTOMER_ID", "Customer ID", Kind.NUMBER),
            new Field("PHONE", "Phone", Kind.TEXT),
            new Field("CUSTOMER_NAME", "Customer Name", Kind.TEXT),
            new Field("ADDRESS", "Address", Kind.TEXT)
        ),

        new TableConfig("EMPLOYEE", "EMPLOYEE_ID",
            new Field("EMPLOYEE_ID", "Employee ID", Kind.NUMBER),
            new Field("EMPLOYEE_NAME", "Employee Name", Kind.TEXT),
            new Field("JOB_TITLE", "Job Title", Kind.TEXT),
            new Field("HIRE_DATE", "Hire Date (YYYY-MM-DD)", Kind.DATE),
            new Field("SALARY", "Salary", Kind.NUMBER)
        ),

        new TableConfig("SALE", "SALE_ID",
            new Field("SALE_ID", "Sale ID", Kind.NUMBER),
            new Field("SALE_DATE", "Sale Date (YYYY-MM-DD)", Kind.DATE),
            new Field("CUSTOMER_ID", "Customer", Kind.FK, CUSTOMER_LOV),
            new Field("EMPLOYEE_ID", "Employee", Kind.FK, EMPLOYEE_LOV)
        ),

        new TableConfig("SALE_DETAILS", "SALE_DETAILS_ID",
            new Field("SALE_DETAILS_ID", "Sale Details ID", Kind.NUMBER),
            new Field("MEDICINE_ID", "Medicine", Kind.FK, MEDICINE_LOV),
            new Field("SALE_ID", "Sale", Kind.FK, SALE_LOV),
            new Field("UNIT_PRICE", "Unit Price", Kind.NUMBER),
            new Field("QUANTITY", "Quantity", Kind.NUMBER)
        )
    );

    // ================= START APPLICATION =================

    @Override
    public void start(Stage stage) {

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: " + background + ";");

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(25));

        sidebar = createSidebar();

        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(contentArea);

        addPage("Dashboard", makeDashboardPage(), null);

        for (TableConfig config : configs) {
            VBox[] page = makeCrudPage(config);
            addPage(config.table, page[0], () -> page[1].setVisible(true));
        }

        String salesSQL =
            "SELECT S.SALE_ID, S.SALE_DATE, C.CUSTOMER_NAME, E.EMPLOYEE_NAME, " +
            "SUM(SD.QUANTITY * SD.UNIT_PRICE) AS INVOICE_TOTAL " +
            "FROM SALE S JOIN CUSTOMER C ON S.CUSTOMER_ID=C.CUSTOMER_ID " +
            "JOIN EMPLOYEE E ON S.EMPLOYEE_ID=E.EMPLOYEE_ID " +
            "JOIN SALE_DETAILS SD ON S.SALE_ID=SD.SALE_ID " +
            "GROUP BY S.SALE_ID,S.SALE_DATE,C.CUSTOMER_NAME,E.EMPLOYEE_NAME " +
            "ORDER BY S.SALE_DATE";

        String purchaseSQL =
            "SELECT P.PURCHASE_ID, P.PURCHASE_DATE, SP.SUPPLIER_NAME, " +
            "SUM(PD.QUANTITY) AS TOTAL_QUANTITY, " +
            "SUM(PD.QUANTITY * PD.UNIT_COST) AS TOTAL_COST " +
            "FROM PURCHASE P JOIN SUPPLIER SP ON P.SUPPLIER_ID=SP.SUPPLIER_ID " +
            "JOIN PURCHASE_DETAILS PD ON P.PURCHASE_ID=PD.PURCHASE_ID " +
            "GROUP BY P.PURCHASE_ID,P.PURCHASE_DATE,SP.SUPPLIER_NAME " +
            "ORDER BY P.PURCHASE_DATE";

        VBox[] salesPage = makeReportPage("Sales Report", salesSQL);
        addPage("Sales Report", salesPage[0], () -> salesPage[1].setVisible(true));

        VBox[] purchasePage = makeReportPage("Purchase Report", purchaseSQL);
        addPage("Purchase Report", purchasePage[0], () -> purchasePage[1].setVisible(true));

        showPage("Dashboard");

        Scene scene = new Scene(mainLayout, 1350, 820);

        stage.setTitle("Pharmacy Management System");
        stage.setMinWidth(1050);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    // ================= SIDEBAR =================

    private VBox createSidebar() {

        VBox box = new VBox(12);
        box.setPadding(new Insets(25, 15, 20, 15));
        box.setPrefWidth(235);
        box.setStyle("-fx-background-color: " + navy + ";");

        Label logo = new Label("✚ PHARMA");
        logo.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Label subtitle = new Label("MANAGEMENT SYSTEM");
        subtitle.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-text-fill: #AFC4D8;"
        );

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #52677F;");

        Label menuTitle = new Label("MAIN MENU");
        menuTitle.setStyle(
            "-fx-text-fill: #9FB5CA;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        VBox menu = new VBox(7);
        menu.setPadding(new Insets(5, 0, 5, 0));

        for (String name : List.of(
                "Dashboard",
                "CATEGORY",
                "MEDICINE",
                "SUPPLIER",
                "CUSTOMER",
                "EMPLOYEE",
                "PURCHASE",
                "PURCHASE_DETAILS",
                "SALE",
                "SALE_DETAILS",
                "Sales Report",
                "Purchase Report"
        )) {

            Button button = new Button("   " + getMenuIcon(name) + "   " + name);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setPrefHeight(43);

            button.setStyle(menuButtonStyle(false));

            button.setOnAction(e -> showPage(name));

            menuButtons.put(name, button);
            menu.getChildren().add(button);
        }

        ScrollPane scroll = new ScrollPane(menu);
        scroll.setFitToWidth(true);
        scroll.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;"
        );
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label footer = new Label("Pharmacy System\nJavaFX + Oracle");
        footer.setStyle(
            "-fx-text-fill: #AFC4D8;" +
            "-fx-font-size: 11px;"
        );

        box.getChildren().addAll(
            logo, subtitle, separator, menuTitle, scroll, footer
        );

        return box;
    }

    private String getMenuIcon(String name) {

        switch (name) {
            case "Dashboard": return "⌂";
            case "CATEGORY": return "▦";
            case "MEDICINE": return "✚";
            case "SUPPLIER": return "▣";
            case "CUSTOMER": return "♙";
            case "EMPLOYEE": return "♟";
            case "PURCHASE": return "↓";
            case "PURCHASE_DETAILS": return "▤";
            case "SALE": return "↑";
            case "SALE_DETAILS": return "▤";
            case "Sales Report": return "▥";
            case "Purchase Report": return "▥";
            default: return "•";
        }
    }

    private String menuButtonStyle(boolean active) {

        if (active) {
            return
                "-fx-background-color: " + teal + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;";
        }

        return
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #DCE7F1;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;";
    }

    // ================= PAGE NAVIGATION =================

    private void addPage(String name, Node page, Runnable loader) {
        pages.put(name, page);
        if (loader != null) {
            pageLoaders.put(name, loader);
        }
    }

    private void showPage(String name) {

        Node page = pages.get(name);

        if (page == null) return;

        contentArea.getChildren().setAll(page);

        Button selected = menuButtons.get(name);

        for (Map.Entry<String, Button> entry : menuButtons.entrySet()) {
            entry.getValue().setStyle(
                menuButtonStyle(entry.getKey().equals(name))
            );
        }

        if (pageLoaders.containsKey(name)) {
            pageLoaders.get(name).run();
        }
    }

    // ================= DASHBOARD =================

    private Node makeDashboardPage() {

        VBox root = new VBox(22);
        root.setPadding(new Insets(15));

        Label title = new Label("Welcome to Pharmacy Management");
        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + navy + ";"
        );

        Label subtitle = new Label(
            "Manage medicines, suppliers, customers, employees and transactions."
        );
        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #718096;"
        );

        VBox welcome = new VBox(10, title, subtitle);
        welcome.setPadding(new Insets(25));
        welcome.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;"
        );

        Label section = new Label("SYSTEM MODULES");
        section.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + navy + ";"
        );

        GridPane cards = new GridPane();
        cards.setHgap(15);
        cards.setVgap(15);

        String[][] modules = {
            {"✚", "Medicines", "MEDICINE"},
            {"▦", "Categories", "CATEGORY"},
            {"▣", "Suppliers", "SUPPLIER"},
            {"♙", "Customers", "CUSTOMER"},
            {"♟", "Employees", "EMPLOYEE"},
            {"↓", "Purchases", "PURCHASE"},
            {"↑", "Sales", "SALE"},
            {"▥", "Sales Report", "Sales Report"}
        };

        for (int i = 0; i < modules.length; i++) {

            final String pageName = modules[i][2];

            VBox card = new VBox(10);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setPadding(new Insets(20));
            card.setPrefHeight(125);
            card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E5EAF0;" +
                "-fx-border-radius: 12;"
            );

            Label icon = new Label(modules[i][0]);
            icon.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-text-fill: " + teal + ";"
            );

            Label label = new Label(modules[i][1]);
            label.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + navy + ";"
            );

            card.getChildren().addAll(icon, label);

            card.setOnMouseClicked(e -> showPage(pageName));
            card.setStyle(card.getStyle() + "-fx-cursor: hand;");

            cards.add(card, i % 3, i / 3);
        }

        Button test = new Button("Test Oracle Connection");
        test.setStyle(primaryButtonStyle());

        Label status = new Label("Connection not tested yet.");
        status.setStyle("-fx-text-fill: #718096;");

        test.setOnAction(e -> {
            try (Connection ignored = DBConnection.getConnection()) {
                status.setText("✓ Connected successfully to Oracle Database.");
                status.setStyle("-fx-text-fill: #159D65;");
            } catch (SQLException ex) {
                status.setText("Connection failed: " + ex.getMessage());
                status.setStyle("-fx-text-fill: #D9534F;");
            }
        });

        VBox connectionCard = new VBox(12,
            new Label("DATABASE CONNECTION"),
            test,
            status
        );

        connectionCard.setPadding(new Insets(20));
        connectionCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        root.getChildren().addAll(
            welcome, section, cards, connectionCard
        );

        return root;
    }

    // ================= CRUD PAGE =================

    private VBox[] makeCrudPage(TableConfig config) {

        VBox root = new VBox(15);
        root.setPadding(new Insets(10));

        Label heading = new Label(config.table + " MANAGEMENT");
        heading.setStyle(
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + navy + ";"
        );

        Label description = new Label(
            "Insert, update, delete, search and navigate records."
        );
        description.setStyle("-fx-text-fill: #718096;");

        VBox titleBox = new VBox(6, heading, description);

        Map<String, Control> formControls = new LinkedHashMap<>();

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(13);

        int row = 0;

        for (Field field : config.fields) {

            Control control;

            if (field.kind == Kind.FK) {

                ComboBox<Option> combo = new ComboBox<>();
                combo.setMaxWidth(Double.MAX_VALUE);
                combo.setPrefHeight(37);
                combo.setPromptText("Select " + field.label);
                loadLov(field, combo);
                control = combo;

            } else {

                TextField text = new TextField();
                text.setPrefHeight(37);
                text.setPromptText(field.label);

                if (field.name.equals(config.pk)) {
                    text.setDisable(true);
                    text.setPromptText("Generated by database trigger");
                }

                control = text;
            }

            control.setStyle(
                "-fx-background-color: #F8FAFC;" +
                "-fx-border-color: #DCE4ED;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;"
            );

            formControls.put(field.name, control);

            Label label = new Label(field.label);
            label.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + textColor + ";"
            );

            form.add(label, 0, row);
            form.add(control, 1, row);

            row++;
        }

        VBox formCard = new VBox(18);
        formCard.setPadding(new Insets(20));
        formCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAF0;" +
            "-fx-border-radius: 12;"
        );

        Label formTitle = new Label("RECORD INFORMATION");
        formTitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + navy + ";"
        );

        formCard.getChildren().addAll(formTitle, form);

        TableView<ObservableList<String>> table = createTable(config);

        table.setPrefHeight(400);
        table.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #E5EAF0;" +
            "-fx-background-radius: 10;" +
            "-fx-border-radius: 10;"
        );

        Label tableTitle = new Label("RECORDS");
        tableTitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + navy + ";"
        );

        VBox tableCard = new VBox(12, tableTitle, table);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        Button insert = createButton("＋ Insert", teal);
        Button update = createButton("✎ Update", "#3975B9");
        Button delete = createButton("✕ Delete", "#D9534F");
        Button clear = createButton("Clear", "#718096");
        Button refresh = createButton("↻ Refresh", navy);

        insert.setOnAction(e -> insertRecord(config, formControls, table));
        update.setOnAction(e -> updateRecord(config, formControls, table));
        delete.setOnAction(e -> deleteRecord(config, formControls, table));
        clear.setOnAction(e -> clearForm(config, formControls));
        refresh.setOnAction(e -> loadTable(config, table));

        HBox actions = new HBox(8, insert, update, delete, clear, refresh);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button first = createButton("|<", navy);
        Button back = createButton("< Back", navy);
        Button next = createButton("Next >", navy);
        Button last = createButton(">|", navy);

        first.setOnAction(e -> navigate(table, 0));
        back.setOnAction(e -> navigate(
            table, table.getSelectionModel().getSelectedIndex() - 1
        ));
        next.setOnAction(e -> navigate(
            table, table.getSelectionModel().getSelectedIndex() + 1
        ));
        last.setOnAction(e -> navigate(
            table, table.getItems().size() - 1
        ));

        HBox navigation = new HBox(8, first, back, next, last);
        navigation.setAlignment(Pos.CENTER_LEFT);

        VBox left = new VBox(15, formCard, actions, navigation);
        left.setPrefWidth(400);
        left.setMinWidth(340);

        table.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldRow, newRow) -> {
                if (newRow != null) {
                    fillForm(config, newRow, formControls);
                }
            }
        );

        SplitPane split = new SplitPane(left, tableCard);
        split.setDividerPositions(0.38);

        VBox.setVgrow(split, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(titleBox, split);
        VBox.setVgrow(split, Priority.ALWAYS);

        // Invisible node used to refresh the current page.
        Label refreshSignal = new Label();
        refreshSignal.setVisible(false);
        refreshSignal.setManaged(false);
        root.getChildren().add(refreshSignal);

        Runnable reload = () -> {
            reloadLovs(config, formControls);
            loadTable(config, table);
        };

        VBox loader = new VBox();
        loader.setVisible(false);
        loader.setManaged(false);
        loader.setOnMouseClicked(e -> reload.run());

        return new VBox[]{root, loader};
    }

    // ================= TABLE VIEW =================

    private TableView<ObservableList<String>> createTable(TableConfig config) {

        TableView<ObservableList<String>> table = new TableView<>();

        for (int i = 0; i < config.fields.size(); i++) {

            final int index = i;

            TableColumn<ObservableList<String>, String> column =
                new TableColumn<>(config.fields.get(i).label);

            column.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().get(index))
            );

            table.getColumns().add(column);
        }

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        return table;
    }

    // ================= LOV =================

    private void loadLov(Field field, ComboBox<Option> combo) {

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(field.lovSql)) {

            List<Option> options = new ArrayList<>();

            while (rs.next()) {
                options.add(new Option(
                    rs.getString(1),
                    rs.getString(2)
                ));
            }

            combo.setItems(FXCollections.observableArrayList(options));
            combo.setPromptText("Select " + field.label);

        } catch (SQLException ex) {
            combo.setPromptText("LOV load failed");
        }
    }

    private void reloadLovs(
        TableConfig config,
        Map<String, Control> controls
    ) {

        for (Field field : config.fields) {

            if (field.kind == Kind.FK) {

                @SuppressWarnings("unchecked")
                ComboBox<Option> combo =
                    (ComboBox<Option>) controls.get(field.name);

                loadLov(field, combo);
            }
        }
    }

    // ================= LOAD RECORDS =================

    private void loadTable(
        TableConfig config,
        TableView<ObservableList<String>> table
    ) {

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(selectSql(config))) {

            ObservableList<ObservableList<String>> rows =
                FXCollections.observableArrayList();

            while (rs.next()) {

                ObservableList<String> values =
                    FXCollections.observableArrayList();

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

        for (Field field : config.fields) {
            columns.add(field.name);
        }

        return "SELECT " + columns +
            " FROM " + config.table +
            " ORDER BY " + config.pk;
    }

    // ================= INSERT =================

    private void insertRecord(
        TableConfig config,
        Map<String, Control> controls,
        TableView<ObservableList<String>> table
    ) {

        try (Connection con = DBConnection.getConnection()) {

            StringJoiner columns = new StringJoiner(", ");
            StringJoiner marks = new StringJoiner(", ");

            for (Field field : config.fields) {
                columns.add(field.name);
                marks.add("?");
            }

            String sql = "INSERT INTO " + config.table +
                " (" + columns + ") VALUES (" + marks + ")";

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

    // ================= UPDATE =================

    private void updateRecord(
        TableConfig config,
        Map<String, Control> controls,
        TableView<ObservableList<String>> table
    ) {

        ObservableList<String> selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            info("Select a record first.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            StringJoiner assignments = new StringJoiner(", ");

            for (Field field : config.fields) {

                if (!field.name.equals(config.pk)) {
                    assignments.add(field.name + "=?");
                }
            }

            String sql = "UPDATE " + config.table +
                " SET " + assignments +
                " WHERE " + config.pk + "=?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                bindFormValues(ps, config, controls, true);

                ps.setBigDecimal(
                    config.fields.size(),
                    new BigDecimal(selected.get(0))
                );

                ps.executeUpdate();
            }

            loadTable(config, table);
            info("Record updated successfully.");

        } catch (Exception ex) {
            showError("Update " + config.table, ex);
        }
    }

    // ================= DELETE =================

    private void deleteRecord(
        TableConfig config,
        Map<String, Control> controls,
        TableView<ObservableList<String>> table
    ) {

        ObservableList<String> selected =
            table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            info("Select a record first.");
            return;
        }

        Alert confirm = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Delete selected record from " + config.table + "?",
            ButtonType.YES,
            ButtonType.NO
        );

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM " + config.table +
                 " WHERE " + config.pk + "=?"
             )) {

            ps.setBigDecimal(1, new BigDecimal(selected.get(0)));
            ps.executeUpdate();

            loadTable(config, table);
            clearForm(config, controls);

            info("Record deleted successfully.");

        } catch (Exception ex) {
            showError("Delete " + config.table, ex);
        }
    }

    // ================= FORM VALUES =================

    private void bindFormValues(
        PreparedStatement ps,
        TableConfig config,
        Map<String, Control> controls,
        boolean updating
    ) throws Exception {

        int parameter = 1;

        for (Field field : config.fields) {

            if (updating && field.name.equals(config.pk)) {
                continue;
            }

            Control control = controls.get(field.name);

            if (field.kind == Kind.FK) {

                @SuppressWarnings("unchecked")
                ComboBox<Option> combo = (ComboBox<Option>) control;

                Option option = combo.getValue();

                if (option == null) {
                    ps.setNull(parameter++, Types.NUMERIC);
                } else {
                    ps.setBigDecimal(
                        parameter++,
                        new BigDecimal(option.id)
                    );
                }

            } else {

                String value = ((TextField) control).getText().trim();

                if (field.kind == Kind.NUMBER) {

                    if (value.isEmpty()) {
                        ps.setNull(parameter++, Types.NUMERIC);
                    } else {
                        ps.setBigDecimal(
                            parameter++,
                            new BigDecimal(value)
                        );
                    }

                } else if (field.kind == Kind.DATE) {

                    if (value.isEmpty()) {
                        ps.setNull(parameter++, Types.DATE);
                    } else {
                        ps.setDate(
                            parameter++,
                            java.sql.Date.valueOf(value)
                        );
                    }

                } else {

                    if (value.isEmpty()) {
                        ps.setNull(parameter++, Types.VARCHAR);
                    } else {
                        ps.setString(parameter++, value);
                    }
                }
            }
        }
    }

    // ================= FILL FORM =================

    private void fillForm(
        TableConfig config,
        ObservableList<String> row,
        Map<String, Control> controls
    ) {

        for (int i = 0; i < config.fields.size(); i++) {

            Field field = config.fields.get(i);
            String value = row.get(i);

            Control control = controls.get(field.name);

            if (field.kind == Kind.FK) {

                @SuppressWarnings("unchecked")
                ComboBox<Option> combo = (ComboBox<Option>) control;

                for (Option option : combo.getItems()) {

                    if (option.id.equals(value)) {
                        combo.setValue(option);
                        break;
                    }
                }

            } else {

                ((TextField) control).setText(value);
            }
        }
    }

    // ================= CLEAR FORM =================

    private void clearForm(
        TableConfig config,
        Map<String, Control> controls
    ) {

        for (Field field : config.fields) {

            Control control = controls.get(field.name);

            if (control instanceof TextField text) {
                text.clear();

            } else if (control instanceof ComboBox<?> combo) {
                combo.getSelectionModel().clearSelection();
            }
        }
    }

    // ================= NAVIGATION =================

    private void navigate(
        TableView<ObservableList<String>> table,
        int index
    ) {

        if (table.getItems() == null || table.getItems().isEmpty()) {
            return;
        }

        int safe = Math.max(
            0,
            Math.min(index, table.getItems().size() - 1)
        );

        table.getSelectionModel().select(safe);
        table.scrollTo(safe);
    }

    // ================= REPORTS =================

    private VBox[] makeReportPage(String title, String sql) {

        VBox root = new VBox(18);
        root.setPadding(new Insets(12));

        Label heading = new Label(title);
        heading.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + navy + ";"
        );

        Label description = new Label(
            "View and refresh transaction report data."
        );
        description.setStyle("-fx-text-fill: #718096;");

        TableView<ObservableList<String>> reportTable =
            new TableView<>();

        reportTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        reportTable.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #E5EAF0;"
        );

        Button refresh = createButton("↻ Refresh Report", teal);

        Label status = new Label(
            "Report data from Oracle Database."
        );

        status.setStyle("-fx-text-fill: #718096;");

        refresh.setOnAction(e ->
            loadReport(sql, reportTable, status)
        );

        HBox toolbar = new HBox(15, refresh, status);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(15, toolbar, reportTable);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        VBox.setVgrow(reportTable, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox.setVgrow(root, Priority.ALWAYS);

        root.getChildren().addAll(
            heading, description, card
        );

        Label loader = new Label();
        loader.setVisible(false);
        loader.setManaged(false);

        VBox[] result = {root, new VBox()};
        result[1].setOnMouseClicked(e ->
            loadReport(sql, reportTable, status)
        );

        // Load the report when the page is opened.
        result[1].setVisible(false);

        return result;
    }

    private void loadReport(
        String sql,
        TableView<ObservableList<String>> table,
        Label status
    ) {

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
                    new ReadOnlyStringWrapper(
                        data.getValue().get(index)
                    )
                );

                table.getColumns().add(column);
            }

            ObservableList<ObservableList<String>> rows =
                FXCollections.observableArrayList();

            while (rs.next()) {

                ObservableList<String> values =
                    FXCollections.observableArrayList();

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

    // ================= BUTTON DESIGN =================

    private Button createButton(String title, String color) {

        Button button = new Button(title);

        button.setPrefHeight(36);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 8 15 8 15;"
        );

        return button;
    }

    private String primaryButtonStyle() {

        return
            "-fx-background-color: " + teal + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10 18 10 18;" +
            "-fx-cursor: hand;";
    }

    // ================= ALERTS =================

    private void info(String message) {

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION,
            message,
            ButtonType.OK
        );

        alert.setTitle("Pharmacy System");
        alert.setHeaderText("Operation Information");
        alert.showAndWait();
    }

    private void showError(String title, Exception ex) {

        Alert alert = new Alert(
            Alert.AlertType.ERROR,
            title + ":\n" + ex.getMessage(),
            ButtonType.OK
        );

        alert.setTitle("Database Error");
        alert.setHeaderText("Operation Failed");
        alert.showAndWait();
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        launch(args);
    }
}
