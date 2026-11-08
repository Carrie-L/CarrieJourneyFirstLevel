package com.carrie.carriejourneyfirstlevel

interface Repository<T> {
    suspend fun getAll(): List<T>
    suspend fun getById(id: Int): T?
}

class FakeApartmentRepository(
    private val apartmentsById: Map<Int, Apartment> = linkedMapOf(
        1 to Apartment(1, "中目黑27㎡", 100000, 5),
        2 to Apartment(2, "板桥47㎡", 80000, 3),
        3 to Apartment(3, "江源37㎡", 70000, 6),
        4 to Apartment(4, "白金台27㎡", 90000, 2),
        5 to Apartment(5, "埼玉37㎡", 50000, 30),
        6 to Apartment(6, "森林公园27㎡", 40000, 20),
        7 to Apartment(7, "森林公园67㎡", 70000, 8),
        8 to Apartment(8, "大山47㎡", 90000, 1),
        9 to Apartment(9, "大山67㎡", 100000, 9),
        10 to Apartment(10, "清莱87㎡", 60000, 40),
    )
) : Repository<Apartment> {

    override suspend fun getAll(): List<Apartment> {
        return apartmentsById.values.toList()
    }

    override suspend fun getById(id: Int): Apartment? {
        return apartmentsById[id]
    }
}
