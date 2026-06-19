package com.example.demo;

import com.example.demo.dto.CreateCategoryRequest;
import com.example.demo.dto.CreateCartItemRequest;
import com.example.demo.dto.CreateProductRequest;
import com.example.demo.service.CartService;
import com.example.demo.service.CategoryService;
import com.example.demo.service.OrderService;
import com.example.demo.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class ConsoleRunner implements CommandLineRunner {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;

    @Override
    public void run(String... args) {
        Thread thread = new Thread(this::runConsole, "console-runner");
        thread.setDaemon(true);
        thread.start();
    }

    private void runConsole() {
        try (Scanner scanner = new Scanner(System.in)) {
            printHeader();
            while (true) {
                System.out.print("command> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String commandLine = scanner.nextLine().trim();
                if (commandLine.isEmpty()) {
                    continue;
                }
                processCommand(commandLine, scanner);
            }
        } catch (Exception e) {
            System.err.println("Console error: " + e.getMessage());
        }
    }

    private void processCommand(String commandLine, Scanner scanner) {
        String command = commandLine.toLowerCase().trim();
        try {
            switch (command) {
                case "help":
                    printHelp();
                    break;
                case "exit":
                case "quit":
                    System.out.println("Exit command received. Application continues to run.");
                    break;
                case "add-category":
                    addCategory(scanner);
                    break;
                case "list-categories":
                    listCategories();
                    break;
                case "add-product":
                    addProduct(scanner);
                    break;
                case "list-products":
                    listProducts();
                    break;
                case "delete-product":
                    deleteProduct(scanner);
                    break;
                case "add-cart-item":
                    addCartItem(scanner);
                    break;
                case "delete-cart-item":
                    deleteCartItem(scanner);
                    break;
                case "view-cart":
                    viewCart(scanner);
                    break;
                case "checkout":
                    checkoutCart(scanner);
                    break;
                default:
                    System.out.println("Unknown command: " + command + ". Введите help для списка команд.");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void printHeader() {
        System.out.println();
        System.out.println("=== TERMINAL DATA MANAGER ===");
        System.out.println("Введите help для списка команд.");
    }

    private void printHelp() {
        System.out.println("Доступные команды:");
        System.out.println("  help                - показать это сообщение");
        System.out.println("  add-category        - добавить новую категорию");
        System.out.println("  list-categories     - показать все категории");
        System.out.println("  add-product         - добавить новый продукт");
        System.out.println("  list-products       - показать первые продукты");
        System.out.println("  delete-product      - удалить продукт по id");
        System.out.println("  add-cart-item       - добавить товар в корзину");
        System.out.println("  delete-cart-item    - удалить товар из корзины");
        System.out.println("  view-cart           - показать корзину");
        System.out.println("  checkout            - оформить заказ из корзины");
        System.out.println("  exit / quit         - выйти из консольного меню");
    }

    private void addCategory(Scanner scanner) {
        System.out.print("Название категории: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Название не должно быть пустым.");
            return;
        }
        var response = categoryService.create(CreateCategoryRequest.builder().name(name).build());
        System.out.println("Категория создана: id=" + response.getId() + ", name='" + response.getName() + "'");
    }

    private void listCategories() {
        var categories = categoryService.getAll();
        if (categories.isEmpty()) {
            System.out.println("Категорий нет.");
            return;
        }
        System.out.println("Категории:");
        categories.forEach(category -> System.out.println("  id=" + category.getId() + ", name='" + category.getName() + "'"));
    }

    private void addProduct(Scanner scanner) {
        System.out.print("Название продукта: ");
        String name = scanner.nextLine().trim();
        System.out.print("Описание продукта: ");
        String description = scanner.nextLine().trim();
        System.out.print("Цена: ");
        String priceText = scanner.nextLine().trim();
        System.out.print("Количество на складе: ");
        String stockText = scanner.nextLine().trim();
        System.out.print("ID категории: ");
        String categoryText = scanner.nextLine().trim();

        try {
            BigDecimal price = new BigDecimal(priceText);
            Integer stock = Integer.valueOf(stockText);
            Long categoryId = Long.valueOf(categoryText);

            var request = CreateProductRequest.builder()
                    .name(name)
                    .description(description)
                    .price(price)
                    .stockQuantity(stock)
                    .categoryId(categoryId)
                    .build();

            var response = productService.create(request);
            System.out.println("Продукт создан: id=" + response.getId() + ", name='" + response.getName() + "'");
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат числа: " + e.getMessage());
        }
    }

    private void listProducts() {
        var page = productService.getProducts(null, 0, 50);
        if (page.isEmpty()) {
            System.out.println("Продуктов нет.");
            return;
        }
        System.out.println("Продукты:");
        page.getContent().forEach(product -> System.out.println("  id=" + product.getId()
                + ", name='" + product.getName() + "'"
                + ", price=" + product.getPrice()
                + ", stock=" + product.getStockQuantity()
                + ", category='" + product.getCategoryName() + "'"));
    }

    private void deleteProduct(Scanner scanner) {
        System.out.print("ID продукта для удаления: ");
        String text = scanner.nextLine().trim();
        try {
            Long id = Long.valueOf(text);
            productService.delete(id);
            System.out.println("Продукт удалён: id=" + id);
        } catch (NumberFormatException e) {
            System.out.println("Неверный ID: " + text);
        }
    }

    private void addCartItem(Scanner scanner) {
        System.out.print("ID корзины: ");
        String cartText = scanner.nextLine().trim();
        System.out.print("ID продукта: ");
        String productText = scanner.nextLine().trim();
        System.out.print("Количество: ");
        String quantityText = scanner.nextLine().trim();

        try {
            Long cartId = Long.valueOf(cartText);
            Long productId = Long.valueOf(productText);
            Integer quantity = Integer.valueOf(quantityText);
            var request = CreateCartItemRequest.builder()
                    .productId(productId)
                    .quantity(quantity)
                    .build();
            var response = cartService.addItem(cartId, request);
            System.out.println("Товар добавлен. Корзина id=" + response.getId()
                    + ", итого=" + response.getTotalPrice());
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат числа: " + e.getMessage());
        }
    }

    private void deleteCartItem(Scanner scanner) {
        System.out.print("ID корзины: ");
        String cartText = scanner.nextLine().trim();
        System.out.print("ID элемента корзины: ");
        String itemText = scanner.nextLine().trim();
        try {
            Long cartId = Long.valueOf(cartText);
            Long itemId = Long.valueOf(itemText);
            cartService.deleteItem(cartId, itemId);
            System.out.println("Элемент корзины удалён: itemId=" + itemId);
        } catch (NumberFormatException e) {
            System.out.println("Неверный формат числа: " + e.getMessage());
        }
    }

    private void viewCart(Scanner scanner) {
        System.out.print("ID корзины: ");
        String cartText = scanner.nextLine().trim();
        try {
            Long cartId = Long.valueOf(cartText);
            var response = cartService.getCart(cartId);
            System.out.println("Корзина id=" + response.getId()
                    + ", totalPrice=" + response.getTotalPrice());
            response.getItems().forEach(item -> System.out.println("  itemId=" + item.getId()
                    + ", productId=" + item.getProductId()
                    + ", name='" + item.getProductName() + "'"
                    + ", quantity=" + item.getQuantity()));
        } catch (NumberFormatException e) {
            System.out.println("Неверный ID корзины: " + cartText);
        }
    }

    private void checkoutCart(Scanner scanner) {
        System.out.print("ID корзины: ");
        String cartText = scanner.nextLine().trim();
        try {
            Long cartId = Long.valueOf(cartText);
            var response = orderService.checkout(cartId);
            System.out.println("Заказ оформлен: orderId=" + response.getId()
                    + ", totalPrice=" + response.getTotalPrice()
                    + ", status=" + response.getStatus());
        } catch (NumberFormatException e) {
            System.out.println("Неверный ID корзины: " + cartText);
        }
    }
}
