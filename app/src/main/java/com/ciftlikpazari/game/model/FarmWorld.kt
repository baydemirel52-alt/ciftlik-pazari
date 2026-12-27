package com.ciftlikpazari.game.model

object FarmWorld {
    const val WORLD_MIN = 2.0f
    const val WORLD_MAX = 21.5f

    // Player walkable bounds (staying north of the customer counter barrier)
    const val PLAYER_MIN_X = 3.2f
    const val PLAYER_MAX_X = 20.2f
    const val PLAYER_MIN_Y = 4.2f
    const val PLAYER_MAX_Y = 16.4f

    // Key landmark positions
    const val BARN_X = 14.5f
    const val BARN_Y = 5.2f

    // Market counter runs horizontally along Y = 13.8 from X = 9.4 to X = 16.8
    const val COUNTER_Y = 13.8f
    const val COUNTER_START_X = 9.6f
    const val COUNTER_END_X = 16.6f

    // Glowing SELL pad right behind the cash register
    const val SELL_PAD_X = 12.6f
    const val SELL_PAD_Y = 12.5f
    const val SELL_PAD_RADIUS = 1.45f

    // Cash bundle pile area right next to register
    const val CASH_PILE_X = 10.6f
    const val CASH_PILE_Y = 12.6f

    // In-world Upgrade Booth pad
    const val UPGRADE_BOOTH_X = 7.4f
    const val UPGRADE_BOOTH_Y = 12.2f

    // Tractor drop-off barn depot
    const val BARN_DEPOT_X = 14.0f
    const val BARN_DEPOT_Y = 7.8f

    // Customer queue points on south side of counter
    val CUSTOMER_QUEUE_SPOTS = listOf(
        Vec2(12.2f, 15.1f),
        Vec2(13.6f, 15.1f),
        Vec2(15.0f, 15.1f),
        Vec2(11.0f, 15.8f),
        Vec2(16.2f, 15.7f)
    )

    val CUSTOMER_SPAWN = Vec2(19.5f, 17.6f)
    val CUSTOMER_EXIT = Vec2(5.0f, 17.6f)

    // Decorative tree positions outside main work plaza
    val TREE_POSITIONS = listOf(
        Vec2(3.1f, 4.2f), Vec2(5.2f, 3.6f), Vec2(9.0f, 3.6f), Vec2(18.5f, 4.2f),
        Vec2(20.4f, 6.2f), Vec2(20.6f, 13.5f), Vec2(3.2f, 16.8f), Vec2(4.6f, 18.8f),
        Vec2(9.2f, 19.2f), Vec2(14.0f, 19.4f), Vec2(18.8f, 19.2f), Vec2(20.2f, 16.0f)
    )

    // Decorative flower clusters
    val FLOWER_POSITIONS = listOf(
        Vec2(4.2f, 8.8f), Vec2(10.8f, 5.2f), Vec2(18.5f, 8.2f), Vec2(6.5f, 16.5f),
        Vec2(11.5f, 17.6f), Vec2(16.8f, 17.2f), Vec2(19.0f, 12.4f), Vec2(4.5f, 12.5f)
    )

    fun createInitialStations(): MutableList<StationState> = mutableListOf(
        StationState(
            id = "egg_coop",
            name = "Tavuk Kümesi",
            kind = StationKind.PRODUCER,
            outputProduct = ProductType.EGG,
            worldX = 7.0f,
            worldY = 7.4f,
            pickupX = 9.0f,
            pickupY = 8.9f,
            baseCycleSeconds = 1.65f,
            maxOutputBuffer = 12,
            unlocked = true
        ),
        StationState(
            id = "wheat_field",
            name = "Buğday Tarlası",
            kind = StationKind.PRODUCER,
            outputProduct = ProductType.WHEAT,
            worldX = 6.2f,
            worldY = 14.5f,
            pickupX = 8.2f,
            pickupY = 14.3f,
            baseCycleSeconds = 1.9f,
            maxOutputBuffer = 12,
            unlocked = false
        ),
        StationState(
            id = "cow_pasture",
            name = "İnek Merası",
            kind = StationKind.PRODUCER,
            outputProduct = ProductType.MILK,
            worldX = 18.0f,
            worldY = 10.6f,
            pickupX = 16.0f,
            pickupY = 10.6f,
            baseCycleSeconds = 2.25f,
            maxOutputBuffer = 10,
            unlocked = false
        ),
        StationState(
            id = "bakery",
            name = "Köy Fırını",
            kind = StationKind.PROCESSOR,
            outputProduct = ProductType.BREAD,
            inputRequirements = listOf(ProductType.WHEAT),
            worldX = 11.2f,
            worldY = 6.2f,
            dropoffX = 10.4f,
            dropoffY = 7.4f,
            pickupX = 12.1f,
            pickupY = 7.4f,
            baseCycleSeconds = 2.6f,
            maxOutputBuffer = 8,
            unlocked = false
        ),
        StationState(
            id = "dairy",
            name = "Peynir Mandırası",
            kind = StationKind.PROCESSOR,
            outputProduct = ProductType.CHEESE,
            inputRequirements = listOf(ProductType.MILK),
            worldX = 17.6f,
            worldY = 7.2f,
            dropoffX = 16.4f,
            dropoffY = 8.1f,
            pickupX = 17.6f,
            pickupY = 8.5f,
            baseCycleSeconds = 3.0f,
            maxOutputBuffer = 8,
            unlocked = false
        ),
        StationState(
            id = "patisserie",
            name = "Çiftlik Pastanesi",
            kind = StationKind.PROCESSOR,
            outputProduct = ProductType.CAKE,
            inputRequirements = listOf(ProductType.EGG, ProductType.MILK),
            worldX = 5.4f,
            worldY = 10.8f,
            dropoffX = 6.8f,
            dropoffY = 10.2f,
            pickupX = 6.8f,
            pickupY = 11.4f,
            baseCycleSeconds = 3.5f,
            maxOutputBuffer = 8,
            unlocked = false
        )
    )

    fun createCounterShelves(): MutableList<CounterShelf> = mutableListOf(
        CounterShelf(ProductType.EGG, 10.4f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.WHEAT, 11.6f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.MILK, 13.7f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.BREAD, 14.8f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.CHEESE, 15.8f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.CAKE, 16.7f, COUNTER_Y - 0.1f)
    )

    fun createUnlockPads(): MutableList<UnlockPad> = mutableListOf(
        UnlockPad(
            id = "pad_worker_1",
            label = "İşçi Ali",
            icon = "👷",
            worldX = 11.2f,
            worldY = 9.8f,
            totalCost = 50,
            targetKind = UnlockTargetKind.WORKER_COLLECTOR_1
        ),
        UnlockPad(
            id = "pad_wheat",
            label = "Buğday Tarlası",
            icon = "🌾",
            worldX = 8.4f,
            worldY = 14.2f,
            totalCost = 60,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "wheat_field"
        ),
        UnlockPad(
            id = "pad_cashier",
            label = "Kasiyer Ayşe",
            icon = "👩‍💼",
            worldX = 14.0f,
            worldY = 12.5f,
            totalCost = 90,
            targetKind = UnlockTargetKind.WORKER_CASHIER
        ),
        UnlockPad(
            id = "pad_cows",
            label = "İnek Merası",
            icon = "🐄",
            worldX = 15.8f,
            worldY = 10.6f,
            totalCost = 160,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "cow_pasture"
        ),
        UnlockPad(
            id = "pad_tractor",
            label = "Mini Traktör",
            icon = "🚜",
            worldX = 9.4f,
            worldY = 11.5f,
            totalCost = 220,
            targetKind = UnlockTargetKind.TRACTOR,
            prerequisiteId = "pad_wheat"
        ),
        UnlockPad(
            id = "pad_bakery",
            label = "Köy Fırını",
            icon = "🍞",
            worldX = 11.2f,
            worldY = 7.6f,
            totalCost = 350,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "bakery",
            prerequisiteId = "pad_wheat"
        ),
        UnlockPad(
            id = "pad_worker_2",
            label = "İşçi Zeynep",
            icon = "👩‍🌾",
            worldX = 14.4f,
            worldY = 9.6f,
            totalCost = 450,
            targetKind = UnlockTargetKind.WORKER_COLLECTOR_2,
            prerequisiteId = "pad_worker_1"
        ),
        UnlockPad(
            id = "pad_dairy",
            label = "Peynir Mandırası",
            icon = "🧀",
            worldX = 16.5f,
            worldY = 8.2f,
            totalCost = 700,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "dairy",
            prerequisiteId = "pad_cows"
        ),
        UnlockPad(
            id = "pad_patisserie",
            label = "Çiftlik Pastanesi",
            icon = "🎂",
            worldX = 6.9f,
            worldY = 10.8f,
            totalCost = 1400,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "patisserie",
            prerequisiteId = "pad_dairy"
        )
    )

    fun createWorkers(): MutableList<WorkerState> = mutableListOf(
        WorkerState(
            id = "worker_ali",
            name = "Ali",
            role = WorkerRole.COLLECTOR,
            unlocked = false,
            x = 11.2f,
            y = 9.8f,
            homeX = 11.2f,
            homeY = 9.8f,
            shirtColor = 0xFF1E88E5.toInt()
        ),
        WorkerState(
            id = "worker_ayse",
            name = "Ayşe",
            role = WorkerRole.CASHIER,
            unlocked = false,
            x = SELL_PAD_X + 0.6f,
            y = SELL_PAD_Y,
            homeX = SELL_PAD_X + 0.6f,
            homeY = SELL_PAD_Y,
            shirtColor = 0xFFEC407A.toInt()
        ),
        WorkerState(
            id = "worker_zeynep",
            name = "Zeynep",
            role = WorkerRole.COLLECTOR,
            unlocked = false,
            x = 14.4f,
            y = 9.6f,
            homeX = 14.4f,
            homeY = 9.6f,
            shirtColor = 0xFF8E24AA.toInt()
        ),
        WorkerState(
            id = "worker_tractor",
            name = "Traktör",
            role = WorkerRole.TRACTOR,
            unlocked = false,
            x = 9.4f,
            y = 11.5f,
            homeX = BARN_DEPOT_X,
            homeY = BARN_DEPOT_Y,
            shirtColor = 0xFFD32F2F.toInt()
        )
    )

    fun createAmbientAnimals(): MutableList<AmbientAnimal> = mutableListOf(
        // Chickens inside egg coop pen (5.2..8.5, 5.8..8.6)
        AmbientAnimal(false, 6.0f, 6.6f, 5.4f, 8.2f, 6.0f, 8.4f, waitTimer = 0.5f),
        AmbientAnimal(false, 7.2f, 7.0f, 5.4f, 8.2f, 6.0f, 8.4f, waitTimer = 1.2f),
        AmbientAnimal(false, 6.5f, 8.0f, 5.4f, 8.2f, 6.0f, 8.4f, waitTimer = 1.8f),
        AmbientAnimal(false, 7.8f, 7.7f, 5.4f, 8.2f, 6.0f, 8.4f, waitTimer = 0.9f),
        // Cows inside cow pasture (16.8..19.8, 9.2..12.2)
        AmbientAnimal(true, 17.5f, 10.0f, 16.8f, 19.6f, 9.4f, 12.1f, waitTimer = 1.5f),
        AmbientAnimal(true, 18.8f, 11.1f, 16.8f, 19.6f, 9.4f, 12.1f, waitTimer = 2.1f),
        AmbientAnimal(true, 17.8f, 11.7f, 16.8f, 19.6f, 9.4f, 12.1f, waitTimer = 0.7f)
    )

    fun clampPlayerPosition(x: Float, y: Float): Pair<Float, Float> {
        var cx = x.coerceIn(PLAYER_MIN_X, PLAYER_MAX_X)
        var cy = y.coerceIn(PLAYER_MIN_Y, PLAYER_MAX_Y)
        // Prevent walking through the market counter into customer lane
        if (cx in (COUNTER_START_X - 0.6f)..(COUNTER_END_X + 0.6f) && cy > COUNTER_Y - 0.75f) {
            cy = COUNTER_Y - 0.75f
        }
        // Keep clear of barn solid footprint
        if (cx in 13.0f..16.2f && cy in 3.8f..6.3f) {
            cy = 6.3f
        }
        return cx to cy
    }
}
