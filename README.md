<div align="center">

# 🛒 Proyojon SuperShop

**A modern desktop retail suite: customer storefront + admin console, built with Java Swing.**

![Java](https://img.shields.io/badge/Java-21-orange) ![Swing](https://img.shields.io/badge/UI-Swing%20%2B%20FlatLaf-10B981) ![H2](https://img.shields.io/badge/DB-H2%20embedded-blue) ![Maven](https://img.shields.io/badge/build-Maven-C71A36)

![Admin dashboard](docs/screenshots/dash.png)

</div>

## ✨ Highlights

| | |
|---|---|
| 🎨 **Polished UI** | FlatLaf + Inter font, custom-painted components, **dark / light theme** switch at runtime, animated page transitions |
| 📊 **Analytics dashboard** | Animated KPI counters, smooth revenue area chart with hover tooltips, interactive donut chart, ranked bars, live stock alerts - all hand-drawn with Java2D (no chart library) |
| 🛍️ **Storefront** | Hero banner, debounced live search, category chips, sorting, responsive product grid, stock badges |
| 🧺 **Cart drawer** | Slide-in drawer, quantity steppers, free-delivery progress bar, coupon code (`PROYOJON10`), payment method, confetti on success |
| ✅ **Safe checkout** | Single DB transaction: stock is decremented atomically, order written, cart emptied - or everything rolls back |
| 🧑‍💼 **Admin console** | Product CRUD with validation, search + filter, CSV export, order status workflow, customer leaderboard |
| 🔐 **Security** | Salted **PBKDF2-HMAC-SHA256** password hashing, role-based access (admin vs customer), 100 % parameterised SQL |
| 📦 **Zero setup** | Embedded **H2** database auto-creates the schema and seeds demo data on first launch - no MySQL install needed |

## 🖼️ Screenshots

| Storefront | Cart & checkout |
|---|---|
| ![Shop](docs/screenshots/shop.png) | ![Cart](docs/screenshots/cart_open.png) |
| **Product management** | **Order tracking** |
| ![Products](docs/screenshots/products.png) | ![Orders](docs/screenshots/myorders.png) |
| **Light theme** | **Sign in** |
| ![Light](docs/screenshots/dash_light.png) | ![Login](docs/screenshots/login.png) |

## 🚀 Run it

Requirements: **JDK 21+** and **Maven 3.8+**.

```bash
# run directly
mvn -q compile exec:java

# or build a single runnable jar
mvn -q package
java -jar target/supershop.jar
```

### Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Customer | `demo` | `demo123` |

The sign-in screen has a click-to-fill demo chip. New customers can also register.
Data is stored in `~/.proyojon-supershop/` - delete that folder to reset to fresh demo data
(or point elsewhere with `-Dshop.db=/path/to/db`).

## 🧱 Architecture

```
src/main/java/com/proyojon/shop
├── Main / App          window, navigation, runtime theme switching
├── data/               Db (schema + seed), Repo (all SQL), Models (records), Security (PBKDF2)
├── ui/                 design system: Theme, Btn, Card, Pill, Toast, Charts, Icons, Anim, ...
└── view/               LoginView, Shell (sidebar layout), ShopPage, CartDrawer,
                        MyOrdersPage, AccountPage, Admin{Dashboard,Products,Orders,Customers}Page
```

* **Layered**: views never touch JDBC; `Repo` owns every query.
* **Immutable models** (Java records), try-with-resources everywhere, no static mutable session globals beyond the signed-in user.
* **Own tiny animation engine** (`Anim`) - eased tweens on the EDT drive counters, charts, slide-ins, fades and confetti.
* **Vector icons** drawn with `Path2D`, so there are no image assets or emoji-font surprises.

## 📜 Origin

This project started as a Java OOP learning exercise (plain-Swing screens + MySQL, plain-text passwords).
v2 is a ground-up rebuild focused on UX, architecture and security - see the git history for the journey.

## 👨‍💻 Developer

**G.M. Shahariyar Riyan** - Computer Science & Engineering student.
Interested in software development, full-stack and backend engineering, and problem solving.
