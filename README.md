# 🎋 Nakshee — Women's Indian Clothing E-Commerce Platform

> A complete Spring Boot + Thymeleaf clone inspired by Libas.in, rebranded as **Nakshee**.

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- (Optional) MySQL 8 for production

### Run the Application

```bash
# 1. Unzip the project
unzip nakshee.zip
cd nakshee

# 2. Build & run
mvn spring-boot:run

# 3. Open browser
http://localhost:8080
```

---

## 🔐 Default Credentials

| Role  | Email                | Password   |
|-------|----------------------|------------|
| Admin | admin@nakshee.com    | admin123   |
| User  | user@nakshee.com     | user123    |

---

## 📁 Project Structure

```
nakshee/
├── pom.xml
└── src/main/
    ├── java/com/nakshee/
    │   ├── NaksheeApplication.java
    │   ├── config/
    │   │   ├── SecurityConfig.java       ← Spring Security
    │   │   └── DataSeeder.java           ← Seeds DB with 24 products & categories
    │   ├── controller/
    │   │   ├── HomeController.java       ← Home, search, static pages
    │   │   ├── AuthController.java       ← Login, register
    │   │   ├── ProductController.java    ← Collection listing, product detail
    │   │   ├── CartController.java       ← Cart CRUD
    │   │   ├── CheckoutController.java   ← Checkout, place order
    │   │   ├── AccountController.java    ← Dashboard, orders, wishlist, profile
    │   │   ├── GlobalModelAdvice.java    ← Injects cartCount & navCategories
    │   │   └── ErrorPageController.java  ← 404/500 pages
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Category.java
    │   │   ├── Product.java
    │   │   ├── Cart.java / CartItem.java
    │   │   ├── Order.java / OrderItem.java
    │   │   ├── Address.java
    │   │   └── Review.java
    │   ├── repository/          ← Spring Data JPA interfaces
    │   └── service/             ← Business logic
    └── resources/
        ├── application.properties
        ├── static/
        │   ├── css/main.css              ← Full responsive stylesheet
        │   └── js/main.js                ← Slider, search, mobile nav, animations
        └── templates/
            ├── fragments/layout.html     ← Navbar, footer, announcement bar
            ├── home.html                 ← Hero slider, categories, products, blog
            ├── search.html               ← Search results
            ├── products/
            │   ├── collection.html       ← Product listing with filters & sorting
            │   └── detail.html           ← Product detail, gallery, size picker, reviews
            ├── cart/cart.html            ← Cart with quantity update, coupon
            ├── checkout/
            │   ├── checkout.html         ← Address + payment method
            │   └── success.html          ← Order confirmation
            ├── auth/
            │   ├── login.html            ← Login with remember me
            │   └── register.html         ← Registration form
            ├── account/
            │   ├── dashboard.html        ← Stats, recent orders
            │   ├── orders.html           ← Order history
            │   ├── order-detail.html     ← Order tracker, items, address
            │   ├── profile.html          ← Edit profile, change password
            │   └── wishlist.html         ← Wishlist with move-to-cart
            ├── pages/
            │   ├── about.html
            │   ├── contact.html
            │   ├── faq.html
            │   ├── shipping.html
            │   └── return-policy.html
            └── error/
                ├── 404.html
                └── 500.html
```

---

## ✨ Features Implemented

### 🛍️ Shopping
- [x] Home page with hero slider (3 slides, auto-play)
- [x] Category-based product listing with filters (price range, category)
- [x] Sort products: Newest, Price (Low→High/High→Low), Popular, Best Rated
- [x] Product detail with image gallery, size selector, quantity picker
- [x] Product reviews and star ratings
- [x] Related products section
- [x] Sale badges, discount %, New Arrival tags

### 🔍 Search
- [x] Full-text search across name, description, fabric, colour, category
- [x] Search results page with product count

### 🛒 Cart
- [x] Add to cart (authenticated + guest session)
- [x] Update quantity, remove items
- [x] Cart merge on login (guest → user)
- [x] Order summary with MRP, discount, delivery charge
- [x] Free delivery threshold (₹999+)
- [x] Coupon code UI (ready to wire backend)

### 💳 Checkout
- [x] Saved addresses or new address form
- [x] Payment methods: COD, UPI, Card, Net Banking
- [x] Order placement with order number generation (NK + date + random)
- [x] Order confirmation page

### 👤 Account
- [x] User registration with validation
- [x] Secure login with Spring Security (BCrypt)
- [x] Remember me (7-day cookie)
- [x] Account dashboard with stats
- [x] Order history with status tracking
- [x] Order detail with progress tracker
- [x] Wishlist (add/remove, move to cart)
- [x] Profile edit (name, phone)
- [x] Change password

### 🎨 UI/UX
- [x] Sticky navbar with scroll shadow
- [x] Announcement bar (rotating offers)
- [x] Mega menu dropdowns
- [x] Mobile hamburger menu
- [x] Search bar toggle
- [x] Back to top button
- [x] Product hover animations
- [x] Scroll reveal animations
- [x] Size guide modal
- [x] Testimonials section
- [x] Blog preview section
- [x] Offer banners
- [x] Footer with newsletter, social links, payment icons
- [x] Fully responsive (mobile, tablet, desktop)

### 📦 Categories Seeded
Kurta Sets, Suits, Kurtas, Short Kurtis, Co-ords, Sarees, Plus Sizes, Dresses, Bottoms, Lehengas, Loungewear, Shirts, Tops, Sale

---

## 🗄️ Database

Default: **H2 in-memory** (no setup needed, resets on restart)
- H2 Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:naksheedb`

### Switch to MySQL (Production)

1. Add MySQL dependency to `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/naksheedb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=false
```

---

## 🔧 Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Backend     | Spring Boot 3.2, Spring MVC       |
| Security    | Spring Security 6 (BCrypt)        |
| Templates   | Thymeleaf 3 + Security Extras     |
| Database    | H2 (dev) / MySQL (prod)           |
| ORM         | Spring Data JPA + Hibernate       |
| Frontend    | HTML5, CSS3, Vanilla JS           |
| Fonts       | Playfair Display, Poppins (Google)|
| Icons       | Font Awesome 6                    |
| Build       | Maven                             |

---

## 📋 URL Reference

| URL                           | Description             |
|-------------------------------|-------------------------|
| `/`                           | Home page               |
| `/collections/{slug}`         | Product listing         |
| `/products/{slug}`            | Product detail          |
| `/search?q=keyword`           | Search results          |
| `/cart`                       | Shopping cart           |
| `/checkout`                   | Checkout (auth required)|
| `/checkout/success`           | Order success           |
| `/login`                      | Login                   |
| `/register`                   | Register                |
| `/account`                    | Dashboard (auth)        |
| `/account/orders`             | Order history (auth)    |
| `/account/wishlist`           | Wishlist (auth)         |
| `/account/profile`            | Profile settings (auth) |
| `/pages/about-us`             | About page              |
| `/pages/contact-us`           | Contact page            |
| `/pages/faq`                  | FAQ page                |
| `/pages/shipping-policy`      | Shipping policy         |
| `/pages/return-policy`        | Return policy           |
| `/h2-console`                 | H2 DB console (dev)     |

---

## 📝 Notes

- Product images use Unsplash placeholder URLs — replace with real CDN images for production
- Payment gateway integration (Razorpay/Paytm) is UI-ready, backend logic to be added
- Email notifications are UI-ready, add Spring Mail + templates for production
- The `DataSeeder` populates 24 sample products across all categories on first run

---

*Built with ❤️ — Nakshee Fashion, 2024*
