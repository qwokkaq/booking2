package controller;

import dao.BookingDAO;
import dao.RoomDAO;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import model.Booking;
import model.Room;
import model.User;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MainController {
    // Navigation and User Info
    @FXML
    private Label userLabel;
    @FXML
    private Button themeToggleButton;
    @FXML
    private Button logoutButton;
    
    // Search Section
    @FXML
    private TextField heroSearchField;
    @FXML
    private DatePicker searchStartDatePicker;
    @FXML
    private DatePicker searchEndDatePicker;
    @FXML
    private TextField maxPriceField;
    @FXML
    private Button searchButton;
    
    // Rooms Section
    @FXML
    private HBox carouselContainer;
    @FXML
    private FlowPane roomsContainer;
    @FXML
    private Button prevButton;
    @FXML
    private Button nextButton;
    @FXML
    private Label pageIndicator;
    @FXML
    private TableView<Room> roomsTable;
    @FXML
    private TableColumn<Room, Integer> idCol;
    @FXML
    private TableColumn<Room, String> nameCol;
    @FXML
    private TableColumn<Room, Integer> capacityCol;
    @FXML
    private TableColumn<Room, Double> priceCol;
    
    // Booking Form Section
    @FXML
    private VBox bookingDetailsSection;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private Label selectedRoomLabel;
    @FXML
    private Button bookButton;
    
    // ScrollPane for scrolling to top
    @FXML
    private ScrollPane mainScrollPane;
    
    // My Bookings Section
    @FXML
    private VBox myBookingsSection;
    @FXML
    private TableView<Booking> myBookingsTable;
    @FXML
    private TableColumn<Booking, Integer> bookingIdCol;
    @FXML
    private TableColumn<Booking, String> bookingRoomCol;
    @FXML
    private TableColumn<Booking, String> bookingStartCol;
    @FXML
    private TableColumn<Booking, String> bookingEndCol;
    @FXML
    private TableColumn<Booking, String> bookingActionsCol;

    private User currentUser;
    private RoomDAO roomDAO = new RoomDAO();
    private BookingDAO bookingDAO = new BookingDAO();
    private Stage primaryStage;
    private Room selectedRoom;
    
    // Carousel state
    private List<Room> allRooms = new ArrayList<>();
    private int currentPage = 0;
    private static final int CARDS_PER_PAGE = 3;
    
    // Theme state
    private boolean isDarkMode = false;

    public void setUser(User user) {
        this.currentUser = user;
        if (userLabel != null && user != null) {
            userLabel.setText(user.getUsername());
        }
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    public void initialize() {
        try {
            System.out.println("Initializing MainController...");
            
            // Initialize search date pickers
            try {
                if (searchStartDatePicker != null) {
                    searchStartDatePicker.setValue(LocalDate.now());
                }
                if (searchEndDatePicker != null) {
                    searchEndDatePicker.setValue(LocalDate.now().plusDays(1));
                }
            } catch (Exception e) {
                System.err.println("Error initializing search date pickers: " + e.getMessage());
            }
            
            // Initialize booking date pickers
            try {
                if (startDatePicker != null) {
        startDatePicker.setValue(LocalDate.now());
                }
                if (endDatePicker != null) {
        endDatePicker.setValue(LocalDate.now().plusDays(1));
                }
            } catch (Exception e) {
                System.err.println("Error initializing booking date pickers: " + e.getMessage());
            }
            
            // Initialize selected room label
            try {
                if (selectedRoomLabel != null) {
                    selectedRoomLabel.setText("No room selected");
                }
            } catch (Exception e) {
                System.err.println("Error initializing room labels: " + e.getMessage());
            }

            // Configure room table columns
            try {
                if (idCol != null && nameCol != null && capacityCol != null && priceCol != null) {
        idCol.setCellValueFactory(cellData -> {
            Room room = cellData.getValue();
                        return new SimpleIntegerProperty(room.getID()).asObject();
        });
        nameCol.setCellValueFactory(cellData -> {
            Room room = cellData.getValue();
                        return new SimpleStringProperty(room.getName());
        });
        capacityCol.setCellValueFactory(cellData -> {
            Room room = cellData.getValue();
                        return new SimpleIntegerProperty(room.getCapacity()).asObject();
        });
        priceCol.setCellValueFactory(cellData -> {
            Room room = cellData.getValue();
                        return new SimpleDoubleProperty(room.getPrice()).asObject();
        });

        // Format price column
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });

                    if (roomsTable != null) {
        roomsTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error configuring table columns: " + e.getMessage());
            }

            // Handle room selection
            try {
                if (roomsTable != null) {
                    roomsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                        if (newSelection != null) {
                            selectedRoom = newSelection;
                            if (selectedRoomLabel != null) {
                                selectedRoomLabel.setText(newSelection.getName());
                            }
                            updatePriceSummary();
                        }
                    });
                }
            } catch (Exception e) {
                System.err.println("Error setting up room selection: " + e.getMessage());
            }
            
            // Update price when dates change
            try {
                if (startDatePicker != null) {
                    startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
                        try {
                            updatePriceSummary();
                        } catch (Exception e) {
                            System.err.println("Error updating price summary: " + e.getMessage());
                        }
                    });
                }
                if (endDatePicker != null) {
                    endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
                        try {
                            updatePriceSummary();
                        } catch (Exception e) {
                            System.err.println("Error updating price summary: " + e.getMessage());
                        }
                    });
                }
            } catch (Exception e) {
                System.err.println("Error setting up date listeners: " + e.getMessage());
            }

        // Load rooms
            try {
                loadRooms();
            } catch (Exception e) {
                System.err.println("Error loading rooms: " + e.getMessage());
                e.printStackTrace();
            }
            
            // Configure my bookings table columns
            try {
                configureMyBookingsTable();
            } catch (Exception e) {
                System.err.println("Error configuring bookings table: " + e.getMessage());
            }
            
            // Load user bookings
            try {
                loadMyBookings();
            } catch (Exception e) {
                System.err.println("Error loading bookings: " + e.getMessage());
            }
            
            System.out.println("MainController initialized successfully");
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR in MainController.initialize(): " + e.getMessage());
            e.printStackTrace();
            // Show error alert
            try {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Initialization Error");
                alert.setHeaderText("Failed to initialize main window");
                alert.setContentText("Error: " + e.getMessage() + "\n\nCheck console for details.");
                alert.showAndWait();
            } catch (Exception alertException) {
                System.err.println("Could not show error alert: " + alertException.getMessage());
            }
        }
    }
    
    private void loadRooms() {
        try {
            if (roomsTable != null) {
                roomsTable.getItems().clear();
            }
            if (roomsContainer != null) {
                roomsContainer.getChildren().clear();
            }
            if (carouselContainer != null) {
                carouselContainer.getChildren().clear();
            }
            
            allRooms = roomDAO.getAllRooms();
            if (allRooms == null) {
                allRooms = new ArrayList<>();
            }
            
            if (roomsTable != null) {
                roomsTable.getItems().addAll(allRooms);
            }
            
            // Initialize carousel
            currentPage = 0;
            updateCarousel();
        } catch (Exception e) {
            System.err.println("Error in loadRooms: " + e.getMessage());
            e.printStackTrace();
            allRooms = new ArrayList<>();
        }
    }
    
    private void updateCarousel() {
        try {
            if (carouselContainer == null) {
                return;
            }
            if (allRooms == null || allRooms.isEmpty()) {
                carouselContainer.getChildren().clear();
                if (pageIndicator != null) {
                    pageIndicator.setText("No rooms available");
                }
                return;
            }
            
            carouselContainer.getChildren().clear();
            
            int totalPages = Math.max(1, (int) Math.ceil((double) allRooms.size() / CARDS_PER_PAGE));
            int startIndex = currentPage * CARDS_PER_PAGE;
            int endIndex = Math.min(startIndex + CARDS_PER_PAGE, allRooms.size());
            
            // Show cards for current page
            for (int i = startIndex; i < endIndex; i++) {
                try {
                    Room room = allRooms.get(i);
                    VBox card = createRoomCard(room);
                    carouselContainer.getChildren().add(card);
                } catch (Exception e) {
                    System.err.println("Error creating room card: " + e.getMessage());
                }
            }
            
            // Update page indicator
            if (pageIndicator != null) {
                pageIndicator.setText(String.format("Page %d of %d", currentPage + 1, totalPages));
            }
            
            // Update button states
            if (prevButton != null) {
                prevButton.setDisable(currentPage == 0);
                prevButton.setStyle(currentPage == 0 ? 
                    "-fx-background-color: #cccccc; -fx-text-fill: white; -fx-background-radius: 50px; -fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: default;" :
                    "-fx-background-color: #006ce4; -fx-text-fill: white; -fx-background-radius: 50px; -fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: hand;");
            }
            if (nextButton != null) {
                nextButton.setDisable(currentPage >= totalPages - 1);
                nextButton.setStyle(currentPage >= totalPages - 1 ? 
                    "-fx-background-color: #cccccc; -fx-text-fill: white; -fx-background-radius: 50px; -fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: default;" :
                    "-fx-background-color: #006ce4; -fx-text-fill: white; -fx-background-radius: 50px; -fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: hand;");
            }
        } catch (Exception e) {
            System.err.println("Error in updateCarousel: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handlePrevious() {
        if (currentPage > 0) {
            currentPage--;
            updateCarousel();
        }
    }
    
    @FXML
    private void handleNext() {
        int totalPages = (int) Math.ceil((double) allRooms.size() / CARDS_PER_PAGE);
        if (currentPage < totalPages - 1) {
            currentPage++;
            updateCarousel();
        }
    }
    
    private VBox createRoomCard(Room room) {
        // Create card container (vertical card like in the design)
        VBox card = new VBox(10);
        card.setPrefWidth(320);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10px; -fx-padding: 0; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 5);");
        card.setMaxWidth(320);
        
        // Image container (top of card)
        VBox imageContainer = new VBox();
        imageContainer.setPrefWidth(320);
        imageContainer.setPrefHeight(200);
        imageContainer.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 10px 10px 0 0; -fx-alignment: center;");
        imageContainer.setClip(new Rectangle(320, 200));
        
        // Try to load room image
        ImageView roomImageView = new ImageView();
        roomImageView.setFitWidth(320);
        roomImageView.setFitHeight(200);
        roomImageView.setPreserveRatio(true);
        roomImageView.setSmooth(true);
        roomImageView.setCache(true);
        
        boolean imageLoaded = false;
        
        // Try to load image from resources - try multiple paths
        String[] imagePaths = {
            "/resources/images/rooms/room_" + room.getID() + ".jpg",
            "/resources/images/rooms/room_" + room.getID() + ".png",
            "resources/images/rooms/room_" + room.getID() + ".jpg",
            "resources/images/rooms/room_" + room.getID() + ".png"
        };
        
        for (String imagePath : imagePaths) {
            try {
                java.io.InputStream imageStream = getClass().getResourceAsStream(imagePath);
                if (imageStream != null) {
                    Image roomImage = new Image(imageStream);
                    if (!roomImage.isError()) {
                        roomImageView.setImage(roomImage);
                        imageLoaded = true;
                        break;
                    }
                }
            } catch (Exception e) {
                // Continue to next path
                continue;
            }
        }
        
        // If image not loaded, show placeholder
        if (!imageLoaded) {
            // Create a styled placeholder with room info
            VBox placeholder = new VBox(5);
            placeholder.setPrefWidth(320);
            placeholder.setPrefHeight(200);
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setStyle("-fx-background-color: linear-gradient(to bottom, #d0d0d0, #b0b0b0);");
            
            Label iconLabel = new Label("🏨");
            iconLabel.setStyle("-fx-font-size: 48px;");
            
            Label textLabel = new Label("Room " + room.getID());
            textLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #666;");
            
            Label hintLabel = new Label("Add: room_" + room.getID() + ".jpg");
            hintLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #999;");
            
            placeholder.getChildren().addAll(iconLabel, textLabel, hintLabel);
            imageContainer.getChildren().add(placeholder);
        } else {
            // Image loaded successfully
            imageContainer.getChildren().add(roomImageView);
        }
        
        // Room details (bottom of card)
        VBox detailsContainer = new VBox(10);
        detailsContainer.setStyle("-fx-padding: 15px;");
        
        // Address/ID (like in design)
        Label addressLabel = new Label("Room ID: " + room.getID());
        addressLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        // Capacity icons (bed, bath)
        HBox capacityBox = new HBox(15);
        Label bedLabel = new Label("🛏️ " + room.getCapacity());
        bedLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        Label bathLabel = new Label("🚿 " + (room.getCapacity() > 2 ? "2" : "1"));
        bathLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        capacityBox.getChildren().addAll(bedLabel, bathLabel);
        
        // Room name
        Label nameLabel = new Label(room.getName());
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        // Price
        Label priceLabel = new Label("$" + String.format("%.2f", room.getPrice()));
        priceLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #006ce4;");
        
        // Select button
        Button selectButton = new Button("Select Room");
        selectButton.setStyle("-fx-background-color: #006ce4; -fx-text-fill: white; -fx-background-radius: 5px; -fx-padding: 10px; -fx-font-weight: bold; -fx-cursor: hand; -fx-pref-width: 290;");
        selectButton.setOnAction(e -> {
            selectedRoom = room;
            if (selectedRoomLabel != null) {
                selectedRoomLabel.setText(room.getName() + " - $" + String.format("%.2f", room.getPrice()) + "/night");
            }
            if (roomsTable != null) {
                roomsTable.getSelectionModel().select(room);
            }
            updatePriceSummary();
        });
        
        detailsContainer.getChildren().addAll(addressLabel, capacityBox, nameLabel, priceLabel, selectButton);
        
        card.getChildren().addAll(imageContainer, detailsContainer);
        return card;
    }
    
    private void createRoomCards(List<Room> rooms) {
        // This method is used for search results (shows all filtered rooms in FlowPane)
        if (roomsContainer == null) {
            return;
        }
        roomsContainer.getChildren().clear();
        for (Room room : rooms) {
            VBox card = createRoomCard(room);
            roomsContainer.getChildren().add(card);
        }
    }
    
    private void updatePriceSummary() {
        // Price summary removed in simple version
    }
    
    private void configureMyBookingsTable() {
        bookingIdCol.setCellValueFactory(cellData -> {
            Booking booking = cellData.getValue();
            return new SimpleIntegerProperty(booking.getId()).asObject();
        });
        
        bookingRoomCol.setCellValueFactory(cellData -> {
            Booking booking = cellData.getValue();
            // Get room name from roomId - this is a simplified version
            // In a real app, you might want to join with RoomDAO
            return new SimpleStringProperty("Room #" + booking.getRoomId());
        });
        
        bookingStartCol.setCellValueFactory(cellData -> {
            Booking booking = cellData.getValue();
            return new SimpleStringProperty(booking.getStartDate());
        });
        
        bookingEndCol.setCellValueFactory(cellData -> {
            Booking booking = cellData.getValue();
            return new SimpleStringProperty(booking.getEndDate());
        });
        
        // Actions column with cancel button
        bookingActionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button cancelButton = new Button("Cancel");
            
            {
                cancelButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 5px;");
                cancelButton.setOnAction(e -> {
                    Booking booking = getTableView().getItems().get(getIndex());
                    handleCancelBooking(booking);
                });
            }
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(cancelButton);
                }
            }
        });
    }
    
    private void loadMyBookings() {
        myBookingsTable.getItems().clear();
        if (currentUser == null) {
            return;
        }
        List<Booking> allBookings = bookingDAO.getAllBookings();
        // Filter bookings for current user
        for (Booking booking : allBookings) {
            if (booking.getUserId() == currentUser.getId()) {
                myBookingsTable.getItems().add(booking);
            }
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleViewRooms() {
        myBookingsSection.setVisible(false);
        myBookingsSection.setManaged(false);
        roomsTable.setVisible(true);
        roomsTable.setManaged(true);
        
        // Scroll to top of the page (to the hero/welcome section)
        if (mainScrollPane != null) {
            mainScrollPane.setVvalue(0.0);
        }
    }
    
    @FXML
    private void handleViewMyBookings() {
        roomsTable.setVisible(false);
        roomsTable.setManaged(false);
        myBookingsSection.setVisible(true);
        myBookingsSection.setManaged(true);
        loadMyBookings();
        
        // Scroll to the "Book Selected Room" section
        if (mainScrollPane != null && bookingDetailsSection != null) {
            // Use Platform.runLater to ensure layout is complete before scrolling
            javafx.application.Platform.runLater(() -> {
                try {
                    double targetY = bookingDetailsSection.getBoundsInParent().getMinY();
                    double contentHeight = mainScrollPane.getContent().getBoundsInLocal().getHeight();
                    double viewportHeight = mainScrollPane.getViewportBounds().getHeight();
                    
                    if (contentHeight > viewportHeight) {
                        double vvalue = targetY / (contentHeight - viewportHeight);
                        mainScrollPane.setVvalue(Math.max(0, Math.min(1, vvalue)));
                    }
                } catch (Exception e) {
                    // Fallback: scroll to a reasonable position
                    mainScrollPane.setVvalue(0.5);
                }
            });
        }
    }
    
    @FXML
    private void handleSearch() {
        LocalDate startDate = searchStartDatePicker != null ? searchStartDatePicker.getValue() : null;
        LocalDate endDate = searchEndDatePicker != null ? searchEndDatePicker.getValue() : null;
        String maxPriceText = maxPriceField != null ? maxPriceField.getText() : null;
        
        if (startDate == null || endDate == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Search Error");
            alert.setHeaderText(null);
            alert.setContentText("Please select both check-in and check-out dates!");
            alert.showAndWait();
            return;
        }
        
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Search Error");
            alert.setHeaderText(null);
            alert.setContentText("Check-out date must be after check-in date!");
            alert.showAndWait();
            return;
        }
        
        // Filter rooms by price if specified
        List<Room> allRooms = roomDAO.getAllRooms();
        List<Room> filteredRooms = new ArrayList<>();
        
        if (maxPriceText != null && !maxPriceText.trim().isEmpty()) {
            try {
                double maxPrice = Double.parseDouble(maxPriceText.trim());
                for (Room room : allRooms) {
                    if (room.getPrice() <= maxPrice) {
                        filteredRooms.add(room);
                    }
                }
            } catch (NumberFormatException e) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Invalid Price");
                alert.setHeaderText(null);
                alert.setContentText("Please enter a valid number for max price!");
                alert.showAndWait();
                return;
            }
        } else {
            filteredRooms = allRooms;
        }
        
        // Update display
        if (roomsTable != null) {
            roomsTable.getItems().clear();
            roomsTable.getItems().addAll(filteredRooms);
        }
        // Update carousel with filtered results
        allRooms = filteredRooms;
        currentPage = 0;
        updateCarousel();
        
        // Update booking dates
        if (startDatePicker != null) {
            startDatePicker.setValue(startDate);
        }
        if (endDatePicker != null) {
            endDatePicker.setValue(endDate);
        }
    }
    
    @FXML
    private void handleHeroSearch() {
        // Handle search from hero section
        String searchText = heroSearchField != null ? heroSearchField.getText() : "";
        if (searchText != null && !searchText.trim().isEmpty()) {
            // Filter rooms by name
            List<Room> allRooms = roomDAO.getAllRooms();
            List<Room> filteredRooms = new ArrayList<>();
            String searchLower = searchText.toLowerCase().trim();
            
            for (Room room : allRooms) {
                if (room.getName().toLowerCase().contains(searchLower)) {
                    filteredRooms.add(room);
                }
            }
            
            if (roomsTable != null) {
                roomsTable.getItems().clear();
                roomsTable.getItems().addAll(filteredRooms);
            }
            // Update carousel with filtered results
            allRooms = filteredRooms;
            currentPage = 0;
            updateCarousel();
        } else {
            loadRooms();
        }
    }

    @FXML
    private void handleBookRoom() {
        if (selectedRoom == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select a room from the table!");
            alert.showAndWait();
            return;
        }

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invalid Dates");
            alert.setHeaderText(null);
            alert.setContentText("Please select both check-in and check-out dates!");
            alert.showAndWait();
            return;
        }

        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invalid Dates");
            alert.setHeaderText(null);
            alert.setContentText("Check-out date must be after check-in date!");
            alert.showAndWait();
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Booking booking = new Booking(
                currentUser.getId(),
                selectedRoom.getID(),
                startDate.format(formatter),
                endDate.format(formatter)
        );

        bookingDAO.addBooking(booking);

        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Booking Successful");
        successAlert.setHeaderText(null);
        successAlert.setContentText(String.format("Room '%s' booked successfully from %s to %s!",
                selectedRoom.getName(),
                startDate.format(formatter),
                endDate.format(formatter)));
        successAlert.showAndWait();
        
        // Reset selection
        selectedRoom = null;
        if (selectedRoomLabel != null) {
            selectedRoomLabel.setText("No room selected");
        }
        roomsTable.getSelectionModel().clearSelection();
        
        // Refresh bookings
        loadMyBookings();
    }
    
    @FXML
    private void handleCancelBooking(Booking booking) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Cancel Booking");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Are you sure you want to cancel this booking?\n\nRoom #" + booking.getRoomId() + 
                "\nCheck-in: " + booking.getStartDate() + 
                "\nCheck-out: " + booking.getEndDate());
        
        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Delete booking from database
            boolean deleted = bookingDAO.deleteBooking(booking.getId());
            
            if (deleted) {
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Booking Cancelled");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Your booking has been successfully cancelled.");
                successAlert.showAndWait();
                
                // Refresh bookings list
                loadMyBookings();
            } else {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setHeaderText(null);
                errorAlert.setContentText("Failed to cancel booking. Please try again or contact support.");
                errorAlert.showAndWait();
            }
        }
    }
    
    @FXML
    private void handleTerms() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Terms and Conditions");
        alert.setHeaderText("Terms of Service");
        alert.setContentText("By using this service, you agree to our terms and conditions.\n\nPlease read the full terms at: www.hotelbooking.com/terms");
        alert.showAndWait();
    }
    
    @FXML
    private void handleContact() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Contact Us");
        alert.setHeaderText("Get in Touch");
        alert.setContentText("Email: support@hotelbooking.com\nPhone: +1 (555) 123-4567\n\nWe're here to help!");
        alert.showAndWait();
    }
    
    @FXML
    private void handleThemeToggle() {
        isDarkMode = !isDarkMode;
        applyTheme();
    }
    
    private void applyTheme() {
        if (primaryStage == null) {
            return;
        }
        
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            return;
        }
        
        Parent root = scene.getRoot();
        if (root == null) {
            return;
        }
        
        if (isDarkMode) {
            // Dark theme
            applyDarkTheme(root);
            if (themeToggleButton != null) {
                themeToggleButton.setText("☀️");
            }
        } else {
            // Light theme
            applyLightTheme(root);
            if (themeToggleButton != null) {
                themeToggleButton.setText("🌙");
            }
        }
    }
    
    private void applyDarkTheme(Parent root) {
        // Apply dark theme styles
        if (root instanceof BorderPane) {
            BorderPane borderPane = (BorderPane) root;
            borderPane.setStyle("-fx-background-color: #1a1a1a;");
            
            // Update ScrollPane
            javafx.scene.Node center = borderPane.getCenter();
            if (center instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) center;
                scrollPane.setStyle("-fx-background: #1a1a1a; -fx-border-color: transparent;");
            }
        }
        
        // Apply to all VBox and HBox elements
        applyDarkThemeToNode(root);
    }
    
    private void applyLightTheme(Parent root) {
        // Apply light theme styles
        if (root instanceof BorderPane) {
            BorderPane borderPane = (BorderPane) root;
            borderPane.setStyle("-fx-background-color: #f5f5f5;");
            
            // Update ScrollPane
            javafx.scene.Node center = borderPane.getCenter();
            if (center instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) center;
                scrollPane.setStyle("-fx-background: #f5f5f5; -fx-border-color: transparent;");
            }
        }
        
        // Apply to all VBox and HBox elements
        applyLightThemeToNode(root);
    }
    
    private void applyDarkThemeToNode(javafx.scene.Node node) {
        if (node instanceof javafx.scene.layout.Region) {
            javafx.scene.layout.Region region = (javafx.scene.layout.Region) node;
            String style = region.getStyle();
            
            // Skip navigation bar and buttons (they should stay blue)
            if (style.contains("#003580") || style.contains("#006ce4") || 
                node instanceof Button || (node instanceof javafx.scene.control.Label && style.contains("white"))) {
                // Don't change navigation colors
                if (node instanceof Parent) {
                    for (javafx.scene.Node child : ((Parent) node).getChildrenUnmodifiable()) {
                        applyDarkThemeToNode(child);
                    }
                }
                return;
            }
            
            // Update background colors
            if (style.contains("-fx-background-color: #f5f5f5") || style.contains("-fx-background: #f5f5f5")) {
                region.setStyle(style.replaceAll("-fx-background-color: #f5f5f5", "-fx-background-color: #2a2a2a")
                                    .replaceAll("-fx-background: #f5f5f5", "-fx-background: #2a2a2a"));
            } else if (style.contains("-fx-background-color: white") || style.contains("-fx-background-color: #ffffff")) {
                region.setStyle(style.replaceAll("-fx-background-color: white", "-fx-background-color: #333333")
                                    .replaceAll("-fx-background-color: #ffffff", "-fx-background-color: #333333"));
            } else if (style.contains("-fx-background-color: #f8f9fa")) {
                region.setStyle(style.replace("-fx-background-color: #f8f9fa", "-fx-background-color: #2a2a2a"));
            }
            
            // Update text colors for labels (but not navigation)
            if (node instanceof javafx.scene.control.Label) {
                Label label = (Label) node;
                String labelStyle = label.getStyle();
                if (!labelStyle.contains("white") && !labelStyle.contains("#006ce4")) {
                    if (labelStyle.contains("-fx-text-fill: #333") || labelStyle.contains("-fx-text-fill: #2c3e50")) {
                        label.setStyle(labelStyle.replaceAll("-fx-text-fill: #333", "-fx-text-fill: #e0e0e0")
                                                 .replaceAll("-fx-text-fill: #2c3e50", "-fx-text-fill: #e0e0e0"));
                    } else if (labelStyle.contains("-fx-text-fill: #666") || labelStyle.contains("-fx-text-fill: #7f8c8d")) {
                        label.setStyle(labelStyle.replaceAll("-fx-text-fill: #666", "-fx-text-fill: #b0b0b0")
                                                 .replaceAll("-fx-text-fill: #7f8c8d", "-fx-text-fill: #b0b0b0"));
                    }
                }
            }
        }
        
        if (node instanceof Parent) {
            for (javafx.scene.Node child : ((Parent) node).getChildrenUnmodifiable()) {
                applyDarkThemeToNode(child);
            }
        }
    }
    
    private void applyLightThemeToNode(javafx.scene.Node node) {
        if (node instanceof javafx.scene.layout.Region) {
            javafx.scene.layout.Region region = (javafx.scene.layout.Region) node;
            String style = region.getStyle();
            
            // Revert background colors
            if (style.contains("-fx-background-color: #2a2a2a") || style.contains("-fx-background: #2a2a2a")) {
                region.setStyle(style.replaceAll("-fx-background-color: #2a2a2a", "-fx-background-color: #f5f5f5")
                                    .replaceAll("-fx-background: #2a2a2a", "-fx-background: #f5f5f5"));
            } else if (style.contains("-fx-background-color: #333333")) {
                region.setStyle(style.replace("-fx-background-color: #333333", "-fx-background-color: white"));
            }
            
            // Revert text colors
            if (node instanceof javafx.scene.control.Label) {
                Label label = (Label) node;
                String labelStyle = label.getStyle();
                if (!labelStyle.contains("white") && !labelStyle.contains("#006ce4")) {
                    if (labelStyle.contains("-fx-text-fill: #e0e0e0")) {
                        label.setStyle(labelStyle.replace("-fx-text-fill: #e0e0e0", "-fx-text-fill: #333"));
                    } else if (labelStyle.contains("-fx-text-fill: #b0b0b0")) {
                        label.setStyle(labelStyle.replace("-fx-text-fill: #b0b0b0", "-fx-text-fill: #666"));
                    }
                }
            }
        }
        
        if (node instanceof Parent) {
            for (javafx.scene.Node child : ((Parent) node).getChildrenUnmodifiable()) {
                applyLightThemeToNode(child);
            }
        }
    }
}
