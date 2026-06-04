db = db.getSiblingDB('liverpool_orders');

db.users.createIndex({ email: 1 }, { unique: true });
db.orders.createIndex({ "items.productName": "text" });

db.users.insertMany([
    {
        _id: "user-seed-1",
        fullName: "María González",
        email: "maria@example.com",
        street: "Av. Insurgentes Sur 1602",
        postalCode: "03940",
        colony: "Crédito Constructor",
        municipality: "Benito Juárez",
        state: "Ciudad de México"
    },
    {
        _id: "user-seed-2",
        fullName: "Carlos Ramírez",
        email: "carlos@example.com",
        street: "Calle Madero 45",
        postalCode: "06600",
        colony: "Juárez",
        municipality: "Cuauhtémoc",
        state: "Ciudad de México"
    }
]);

db.orders.insertMany([
    {
        _id: "order-seed-1",
        userId: "user-seed-1",
        userName: "María González",
        userEmail: "maria@example.com",
        items: [
            { productCode: "ELEC-001", productName: "iPhone 15 Pro", quantity: 1, price: NumberDecimal("29999.00") },
            { productCode: "ELEC-002", productName: "AirPods Pro", quantity: 2, price: NumberDecimal("4999.00") }
        ],
        totalAmount: NumberDecimal("39997.00"),
        createdAt: new Date(),
        status: "PENDING"
    },
    {
        _id: "order-seed-2",
        userId: "user-seed-2",
        userName: "Carlos Ramírez",
        userEmail: "carlos@example.com",
        items: [
            { productCode: "ROPA-001", productName: "Camisa Oxford Azul", quantity: 3, price: NumberDecimal("599.00") }
        ],
        totalAmount: NumberDecimal("1797.00"),
        createdAt: new Date(),
        status: "DELIVERED"
    }
]);

print("Seed data loaded successfully");
