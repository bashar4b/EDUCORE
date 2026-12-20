package com.educore.controller;

import com.educore.model.UserAccount;
import com.educore.service.NotificationService;
import com.educore.service.SessionManager;
import com.educore.util.AlertHelper;
import com.educore.util.SceneManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One shared dashboard shell for all four roles (Administrator, Teacher, Student, Parent).
 * The menu, the welcome cards and the title depend on the role of the logged-in user.
 */
public class MainDashboardController {

    private record MenuItem(String label, String fxml, String icon) {
    }

    private record Card(String title, String icon, String target) {
    }

    private static final String DASHBOARD = "Dashboard";

    private static final String BUTTON_NORMAL =
            "-fx-background-color: transparent; -fx-text-fill: #d6e0f2; -fx-font-size: 15px;"
                    + " -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BUTTON_HOVER =
            "-fx-background-color: #1a3763; -fx-text-fill: white; -fx-font-size: 15px;"
                    + " -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BUTTON_SELECTED =
            "-fx-background-color: #2783f6; -fx-text-fill: white; -fx-font-size: 15px;"
                    + " -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;";

    private static final Map<String, List<MenuItem>> MENUS = Map.of(
            "ADMIN", List.of(
                    new MenuItem(DASHBOARD, null, "dashboard"),
                    new MenuItem("Students", "student_management.fxml", "students"),
                    new MenuItem("Teachers", "teacher_management.fxml", "teachers"),
                    new MenuItem("Parents", "parent_management.fxml", "parents"),
                    new MenuItem("Student Profile", "student_profile.fxml", "profile"),
                    new MenuItem("Classrooms", "classroom.fxml", "classrooms"),
                    new MenuItem("Subjects", "subject.fxml", "subjects"),
                    new MenuItem("Schedules", "schedule.fxml", "schedules"),
                    new MenuItem("Gate Log", "gate_log.fxml", "gatelog"),
                    new MenuItem("Reports and Charts", "reports.fxml", "reports"),
                    new MenuItem("Teacher Evaluations", "evaluation.fxml", "evaluations"),
                    new MenuItem("System Settings", null, "settings")),
            "TEACHER", List.of(
                    new MenuItem(DASHBOARD, null, "dashboard"),
                    new MenuItem("Students", "student_management.fxml", "students"),
                    new MenuItem("Parents", "parent_management.fxml", "parents"),
                    new MenuItem("Student Profile", "student_profile.fxml", "profile"),
                    new MenuItem("Homework", "homework.fxml", "evaluations"),
                    new MenuItem("Exams and Grades", "grade.fxml", "reports"),
                    new MenuItem("Attendance", "attendance.fxml", "gatelog"),
                    new MenuItem("My Schedule", "my_schedule.fxml", "schedules"),
                    new MenuItem("Charts", "charts.fxml", "subjects")),
            "STUDENT", List.of(
                    new MenuItem(DASHBOARD, null, "dashboard"),
                    new MenuItem("My Profile", "student_profile.fxml", "profile"),
                    new MenuItem("My Schedule", "my_schedule.fxml", "schedules")),
            "PARENT", List.of(
                    new MenuItem(DASHBOARD, null, "dashboard"),
                    new MenuItem("My Children", "student_profile.fxml", "parents"),
                    new MenuItem("Notifications", "notification.fxml", "evaluations"),
                    new MenuItem("Early Departure", "early_departure.fxml", "gatelog")));

    private static final Map<String, List<Card>> CARDS = Map.of(
            "ADMIN", List.of(
                    new Card("Students\nManagement", "students", "Students"),
                    new Card("Teachers\nManagement", "teachers", "Teachers"),
                    new Card("Schedules\n& Attendance", "schedules", "Schedules"),
                    new Card("Reports\n& Statistics", "reports", "Reports and Charts")),
            "TEACHER", List.of(
                    new Card("Students", "students", "Students"),
                    new Card("Homework", "teachers", "Homework"),
                    new Card("Attendance", "schedules", "Attendance"),
                    new Card("Exams\n& Grades", "reports", "Exams and Grades")),
            "STUDENT", List.of(
                    new Card("My\nProfile", "students", "My Profile"),
                    new Card("My\nSchedule", "schedules", "My Schedule")),
            "PARENT", List.of(
                    new Card("My\nChildren", "students", "My Children"),
                    new Card("Notifications", "reports", "Notifications"),
                    new Card("Early\nDeparture", "schedules", "Early Departure")));

    private static final Map<String, String> TITLES = Map.of(
            "ADMIN", "EduCore - Admin",
            "TEACHER", "EduCore - Teacher",
            "STUDENT", "EduCore - Student",
            "PARENT", "EduCore - Parent");

    private static final Map<String, String> ROLE_NAMES = Map.of(
            "ADMIN", "Administrator",
            "TEACHER", "Teacher",
            "STUDENT", "Student",
            "PARENT", "Parent");

    @FXML
    private Label titleLabel;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label roleLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label timeLabel;
    @FXML
    private VBox menuBox;
    @FXML
    private StackPane contentPane;
    @FXML
    private Button bellButton;
    @FXML
    private Circle bellDot;

    private final NotificationService notificationService = new NotificationService();
    private final Map<String, Button> menuButtons = new HashMap<>();
    private final Map<String, Image> imageCache = new HashMap<>();

    private String role;
    private String selectedLabel;
    private Timeline clock;

    @FXML
    private void initialize() {
        UserAccount user = SessionManager.getCurrentUser();
        if (user == null) {
            SceneManager.switchTo("login.fxml", "EduCore - Login");
            return;
        }

        role = String.valueOf(user.getRole()).toUpperCase(Locale.ROOT);
        if (!MENUS.containsKey(role)) {
            AlertHelper.showError("Unknown role: " + role);
            SceneManager.switchTo("login.fxml", "EduCore - Login");
            return;
        }

        titleLabel.setText(TITLES.get(role));
        welcomeLabel.setText("Welcome, " + user.getUsername());
        roleLabel.setText(ROLE_NAMES.get(role));

        buildMenu();
        startClock();
        open(DASHBOARD);
    }

    // ---------- menu ----------

    private void buildMenu() {
        for (MenuItem item : MENUS.get(role)) {
            Button button = new Button(item.label());
            button.setGraphic(icon(item.icon(), 22));
            button.setGraphicTextGap(16);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(42);
            button.setMinHeight(42);
            button.setPadding(new Insets(0, 0, 0, 18));
            button.setStyle(BUTTON_NORMAL);
            button.setOnMouseEntered(e -> {
                if (!item.label().equals(selectedLabel)) {
                    button.setStyle(BUTTON_HOVER);
                }
            });
            button.setOnMouseExited(e -> {
                if (!item.label().equals(selectedLabel)) {
                    button.setStyle(BUTTON_NORMAL);
                }
            });
            button.setOnAction(e -> open(item.label()));
            menuButtons.put(item.label(), button);
            menuBox.getChildren().add(button);
        }
    }

    private void markSelected(String label) {
        selectedLabel = label;
        menuButtons.forEach((name, button) ->
                button.setStyle(name.equals(label) ? BUTTON_SELECTED : BUTTON_NORMAL));
    }

    // ---------- opening sections ----------

    private void open(String label) {
        updateUnreadCount();

        MenuItem item = MENUS.get(role).stream()
                .filter(m -> m.label().equals(label))
                .findFirst()
                .orElse(null);
        if (item == null) {
            return;
        }

        if (DASHBOARD.equals(label)) {
            markSelected(label);
            contentPane.getChildren().setAll(buildWelcomePage());
            return;
        }

        if (item.fxml() == null) {
            showUnavailable(label);
            return;
        }

        try {
            contentPane.getChildren().setAll(SceneManager.loadView(item.fxml()));
            markSelected(label);
        } catch (RuntimeException e) {
            e.printStackTrace();
            AlertHelper.showError("Cannot open " + label);
        }
    }

    private void showUnavailable(String label) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("EduCore");
        alert.setHeaderText(label);
        alert.setContentText("This feature is not available yet.");
        alert.showAndWait();
    }

    // ---------- welcome page ----------

    private StackPane buildWelcomePage() {
        StackPane page = new StackPane();
        page.setMinSize(0, 0);

        ImageView background = new ImageView(image("welcome_bg.jpg"));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(page.widthProperty());
        background.fitHeightProperty().bind(page.heightProperty());

        Label title = new Label("Welcome to EduCore");
        title.setStyle("-fx-text-fill: #0d2347; -fx-font-size: 52px; -fx-font-weight: bold;");

        Label subtitle = new Label("Smart School Management and Student Tracking System");
        subtitle.setStyle("-fx-text-fill: #5a6b88; -fx-font-size: 20px;");

        Region bar = new Region();
        bar.setPrefSize(76, 7);
        bar.setMaxSize(76, 7);
        bar.setStyle("-fx-background-color: #2783f6; -fx-background-radius: 4;");

        HBox cards = new HBox(16);
        cards.setPadding(new Insets(18, 0, 0, 0));
        for (Card card : CARDS.get(role)) {
            cards.getChildren().add(buildCard(card));
        }

        VBox foreground = new VBox(18, title, subtitle, bar, cards);
        foreground.setAlignment(Pos.CENTER_LEFT);
        foreground.setPadding(new Insets(0, 0, 60, 56));
        foreground.setPickOnBounds(false);

        page.getChildren().addAll(background, foreground);
        return page;
    }

    private VBox buildCard(Card card) {
        ImageView icon = new ImageView(image("card_" + card.icon() + ".png"));
        icon.setFitHeight(56);
        icon.setPreserveRatio(true);

        Label name = new Label(card.title());
        name.setStyle("-fx-text-fill: #0d2347; -fx-font-size: 15px; -fx-font-weight: bold;");
        name.setAlignment(Pos.CENTER);
        name.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox box = new VBox(10, icon, name);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(160, 150);
        box.setMinSize(160, 150);
        box.setMaxSize(160, 150);
        box.setStyle("-fx-background-color: rgba(255,255,255,0.82); -fx-background-radius: 16;");
        box.setEffect(new DropShadow(14, 0, 4, Color.rgb(13, 35, 71, 0.18)));
        box.setCursor(Cursor.HAND);
        box.setOnMouseClicked(e -> open(card.target()));
        return box;
    }

    // ---------- header actions ----------

    @FXML
    private void handleBell() {
        if ("PARENT".equals(role)) {
            open("Notifications");
        } else {
            showUnavailable("Notifications");
        }
    }

    @FXML
    private void handleLogout() {
        if (clock != null) {
            clock.stop();
        }
        SessionManager.logout();
        SceneManager.switchTo("login.fxml", "EduCore - Login");
    }

    private void updateUnreadCount() {
        if (!"PARENT".equals(role)) {
            bellDot.setVisible(false);
            return;
        }
        try {
            bellDot.setVisible(!notificationService.findUnreadForCurrentParent().isEmpty());
        } catch (RuntimeException e) {
            bellDot.setVisible(false);
        }
    }

    // ---------- date and time ----------

    private void startClock() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

        Runnable update = () -> {
            LocalDateTime now = LocalDateTime.now();
            dateLabel.setText(now.format(dateFormat));
            timeLabel.setText(now.format(timeFormat));
        };
        update.run();

        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> update.run()));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    // ---------- images ----------

    private ImageView icon(String name, double size) {
        ImageView view = new ImageView(image("icon_" + name + ".png"));
        view.setFitHeight(size);
        view.setFitWidth(size);
        view.setPreserveRatio(true);
        return view;
    }

    private Image image(String fileName) {
        return imageCache.computeIfAbsent(fileName,
                name -> new Image(getClass().getResourceAsStream("/images/" + name)));
    }
}
