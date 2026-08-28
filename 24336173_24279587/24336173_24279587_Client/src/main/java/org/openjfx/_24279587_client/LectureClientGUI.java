/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.openjfx._24279587_client;

import javafx.concurrent.Task;
import java.io.*;
import java.net.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class LectureClientGUI extends Application {

    private ComboBox<String> actionBox;
    private DatePicker datePicker;
    private ComboBox<String> timeBox;
    private TextField roomField;
    private TextField moduleField;

    private TextArea logArea;
    private Label statusLabel;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private TableView<LectureRow> table;
    private final ObservableList<LectureRow> tableData = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {

        actionBox = new ComboBox<>(FXCollections.observableArrayList("ADD", "REMOVE", "DISPLAY","EARLY", "OTHER"));
        actionBox.setValue("DISPLAY");

        datePicker = new DatePicker(LocalDate.now());

        timeBox = new ComboBox<>(FXCollections.observableArrayList(
                "09:00-10:00", "10:00-11:00", "11:00-12:00",
                "12:00-13:00", "13:00-14:00", "14:00-15:00",
                "15:00-16:00", "16:00-17:00"
        ));
        timeBox.setValue("09:00-10:00");

        roomField = new TextField();
        roomField.setPromptText("e.g. C105");

        moduleField = new TextField();
        moduleField.setPromptText("e.g. CS4076");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("Action:"), 0, 0);
        form.add(actionBox, 1, 0);

        form.add(new Label("Date:"), 0, 1);
        form.add(datePicker, 1, 1);

        form.add(new Label("Time:"), 0, 2);
        form.add(timeBox, 1, 2);

        form.add(new Label("Room:"), 0, 3);
        form.add(roomField, 1, 3);

        form.add(new Label("Module:"), 0, 4);
        form.add(moduleField, 1, 4);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(70);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        Button sendBtn = new Button("Send Request");
        Button stopBtn = new Button("STOP");
        Button clearBtn = new Button("Clear");

        statusLabel = new Label("Status: NOT CONNECTED");

        HBox buttons = new HBox(10, sendBtn, stopBtn, clearBtn, statusLabel);
        buttons.setPadding(new Insets(10));

        VBox top = new VBox(form, buttons);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPromptText("Conversation log...");
        logArea.setPrefRowCount(8);

        table = new TableView<>();
        table.setItems(tableData);

        TableColumn<LectureRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<LectureRow, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));

        TableColumn<LectureRow, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("room"));

        TableColumn<LectureRow, String> moduleCol = new TableColumn<>("Module");
        moduleCol.setCellValueFactory(new PropertyValueFactory<>("module"));

        table.getColumns().addAll(dateCol, timeCol, roomCol, moduleCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(logArea);
        root.setBottom(table);
        BorderPane.setMargin(table, new Insets(10));
        BorderPane.setMargin(logArea, new Insets(10));

        sendBtn.setOnAction(e -> handleSendRequest());

        clearBtn.setOnAction(e -> logArea.clear());

        stopBtn.setOnAction(e -> {
            try {
                if (out == null || in == null || socket == null) {
                    log("ERROR: Not connected to server.");
                    return;
                }

                log("CLIENT: STOP");
                out.println("STOP");

                String response = in.readLine();
                log("SERVER: " + response);

                socket.close();
                sendBtn.setDisable(true);
                statusLabel.setText("Status: STOPPED");

            } catch (IOException ex) {
                log("Error while stopping: " + ex.getMessage());
            }
        });

        Scene scene = new Scene(root, 800, 650);
        stage.setTitle("Lecture Scheduler Client");
        stage.setScene(scene);
        stage.show();

        connectToServer();
    }

    private void handleSendRequest() {
    if (out == null || in == null) {
        log("ERROR: Not connected to server.");
        return;
    }

    String action = actionBox.getValue();
    String req = buildRequestString();

    log("CLIENT: " + req);

    Task<String[]> task = new Task<>() {
        @Override
        protected String[] call() throws Exception {
            out.println(req);
            String response = in.readLine();

            String displayResponse = null;

            if (("ADD".equals(action) || "REMOVE".equals(action) || "EARLY".equals(action))
                    && response != null
                    && response.startsWith("SUCCESS")) {
                out.println("DISPLAY");
                displayResponse = in.readLine();
            }

            return new String[]{response, displayResponse};
        }
    };

    task.setOnSucceeded(ev -> {
        String[] result = task.getValue();

        String response = result[0];
        String displayResponse = result[1];

        log("SERVER: " + response);

        if ("DISPLAY".equals(action)) {
            updateTableFromResponse(response);
        }

        if (displayResponse != null) {
            log("CLIENT: DISPLAY");
            log("SERVER: " + displayResponse);
            updateTableFromResponse(displayResponse);
        }
    });

    task.setOnFailed(ev -> {
        log("Error: " + task.getException().getMessage());
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 5001);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            statusLabel.setText("Status: CONNECTED");
            log("Connected to server on port 5001.");
            refreshScheduleTable();

        } catch (IOException e) {
            statusLabel.setText("Status: CONNECTION FAILED");
            log("Could not connect to server: " + e.getMessage());
        }
    }

    private void refreshScheduleTable() {
        try {
            if (out == null || in == null) {
                return;
            }

            out.println("DISPLAY");
            String displayResponse = in.readLine();

            log("CLIENT: DISPLAY");
            log("SERVER: " + displayResponse);

            updateTableFromResponse(displayResponse);

        } catch (IOException e) {
            log("Could not refresh schedule: " + e.getMessage());
        }
    }

    private String buildRequestString() {
        String action = actionBox.getValue();

        if ("DISPLAY".equals(action)) {
            return "DISPLAY";
        }
        if ("EARLY".equals(action)) {
            return "EARLY";
        }

        if ("OTHER".equals(action)) {
            return "HELLO";
        }

        String date = (datePicker.getValue() == null) ? "" : datePicker.getValue().toString();
        String time = (timeBox.getValue() == null) ? "" : timeBox.getValue();
        String room = roomField.getText().trim();
        String module = moduleField.getText().trim();

        return action + "|" + date + "|" + time + "|" + room + "|" + module;
    }

    private void updateTableFromResponse(String response) {
        tableData.clear();

        if (response == null || response.isBlank() || response.equals("EMPTY")) {
            return;
        }

        String[] rows = response.split(";");

        for (String row : rows) {
            if (row.isBlank()) {
                continue;
            }

            String[] parts = row.split(",");

            if (parts.length == 4) {
                tableData.add(new LectureRow(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim()
                ));
            }
        }
    }

    private void log(String msg) {
        logArea.appendText(msg + "\n");
    }

    public static class LectureRow {
        private final String date;
        private final String time;
        private final String room;
        private final String module;

        public LectureRow(String date, String time, String room, String module) {
            this.date = date;
            this.time = time;
            this.room = room;
            this.module = module;
        }

        public String getDate() { return date; }
        public String getTime() { return time; }
        public String getRoom() { return room; }
        public String getModule() { return module; }
    }

    public static void main(String[] args) {
        launch();
    }
}