# Image Placeholders Guide

This document describes where images should be placed in the FXML design files.

## Login Screen (`login.fxml`)

### Left Panel - Branding Area

1. **Logo/Branding Image**
   - Location: Top-left of the left panel
   - Recommended size: 200x80px (or proportional)
   - Format: PNG with transparency preferred
   - Description: Company/hotel logo
   - How to add: Replace the Label with text "Hotel Booking System" with an ImageView component in Scene Builder

2. **Main Illustration**
   - Location: Center of the left panel
   - Recommended size: 500x400px (or proportional)
   - Format: PNG or JPG
   - Description: Hotel lobby, room interior, or branded illustration
   - How to add: Replace the Region placeholder (currently shows gray background) with an ImageView component in Scene Builder
   - Current placeholder: Gray rounded rectangle with comment "[Placeholder: Add hotel illustration image here]"

## Main Screen (`main.fxml`)

Currently, the main screen uses text-based UI elements. If you want to add images:

1. **Logo in Navigation Bar**
   - Location: Left side of the top navigation bar
   - Recommended size: 120x40px
   - Format: PNG with transparency
   - How to add: Replace or add next to "Hotel Booking System" label

2. **Room Images (Future Enhancement)**
   - If you want to display room images in cards (currently using TableView)
   - Recommended size: 300x200px per room
   - Format: JPG or PNG
   - Location: In room cards if you decide to implement card-based UI

## How to Add Images in Scene Builder

1. Open the FXML file in Scene Builder
2. Locate the placeholder Region or Label
3. Drag an **ImageView** component from the Library panel onto the container
4. In the Properties panel:
   - Set the `image` property to point to your image file
   - Adjust `fitWidth` and `fitHeight` to match recommended sizes
   - Set `preserveRatio` to `true` to maintain aspect ratio
5. Replace or remove the placeholder Label/Region
6. Save the FXML file

## Recommended Image Locations

Store your images in:
- `src/resources/images/logo.png`
- `src/resources/images/hotel-illustration.png`
- `src/resources/images/rooms/` (for room images)

## Notes

- All images are optional - the UI will work without them
- The current design uses background colors and text labels as placeholders
- You can customize colors, fonts, and spacing in Scene Builder without needing images
- Images can be added incrementally - the application functions fully without them

