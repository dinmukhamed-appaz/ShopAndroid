# Wearify

Wearify is an Android shopping app for browsing products, managing a cart, and saving order receipts as PDF files. The catalog loads from the Fake Store API. Cart contents, completed orders, and user preferences are stored on the device.

## Screenshots

### Catalog, product details and cart

<img src="docs/screenshots/catalog.png" alt="Catalog" width="200"> <img src="docs/screenshots/product.png" alt="Product details" width="200"> <img src="docs/screenshots/cart.png" alt="Shopping cart" width="200">

### Receipt, PDF and settings

<img src="docs/screenshots/receipt.png" alt="Order receipt" width="200"> <img src="docs/screenshots/pdf.png" alt="Saved PDF" width="200"> <img src="docs/screenshots/settings.png" alt="Settings" width="200">

## Features

- **Catalog:** Browse a two-column product grid, search by name, and sort by name or price. If loading fails, retry from the catalog screen.
- **Product details:** View a product’s image, description, and price. Add it to the cart from the catalog or its details screen.
- **Shopping cart:** Adjust quantities, remove items, and see the updated total. The cart is saved between app sessions.
- **Checkout:** Place an order and open its receipt. Each receipt shows the order number, date, purchased items, quantities, and total.
- **PDF export:** Select **Download PDF**, choose a folder, and save `Wearify-<orderId>.pdf`. Long receipts continue across multiple pages.
- **Settings:** Switch between light and dark themes and save the preferred catalog sort order.

## Architecture

Wearify follows MVVM. Jetpack Compose screens display state from ViewModels and send user actions back to them. Repositories handle network requests and local data access.

| Component | Role |
|---|---|
| Jetpack Compose, Material 3, Navigation Compose | Display the catalog, product details, cart, receipt, and settings screens. |
| ViewModel, StateFlow, Kotlin coroutines | Manage screen state, loading, errors, and asynchronous operations. |
| Retrofit and Coil | Fetch products from the Fake Store API and load product images. |
| Room | Store cart items, orders, and purchased items locally. |
| Preferences DataStore | Save the theme and catalog sort order. |
| Android PDF generation and system file picker | Create a receipt and save it to the location chosen by the user. |

### Order storage

One order can contain several items. The `orders` table stores the order ID and purchase time. Each row in `order_items` links to its order through `orderId` and preserves the product name, quantity, and unit price at checkout.

The receipt screen and PDF read the same saved order. Prices are stored in cents, so two items purchased at $19.99 appear as $39.98 in both places.

## Run locally

1. Clone the repository:
   `git clone https://github.com/dinmukhamed-appaz/ShopAndroid.git`
2. Open the `ShopAndroid` folder in Android Studio.
3. Install Android SDK Platform 37 if prompted and wait for Gradle sync.
4. Run the `app` configuration on an emulator or device with Android 7.0 (API 24) or later.
5. Connect to the internet to load the catalog.