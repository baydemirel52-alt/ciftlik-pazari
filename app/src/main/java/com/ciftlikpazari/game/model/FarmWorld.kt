package com.ciftlikpazari.game.model

object FarmWorld {
    // Player walkable bounds
    const val PLAYER_MIN_X = 2.6f
    const val PLAYER_MAX_X = 22.0f
    const val PLAYER_MIN_Y = 3.8f
    const val PLAYER_MAX_Y = 17.5f

    // Red Barn + Silo landmark (north-east plaza)
    const val BARN_X = 16.0f
    const val BARN_Y = 4.6f

    // Spacious Market Counter along Y = 14.8 from X = 8.4 to X = 17.8
    const val COUNTER_Y = 14.8f
    const val COUNTER_START_X = 8.4f
    const val COUNTER_END_X = 17.8f

    // Glowing cyan SATIŞ pad right behind the cash register
    const val SELL_PAD_X = 12.6f
    const val SELL_PAD_Y = 13.3f
    const val SELL_PAD_RADIUS = 1.45f

    // Cash bundle stack zone beside register (cleanly separated!)
    const val CASH_PILE_X = 9.8f
    const val CASH_PILE_Y = 13.4f

    // Dedicated Golden Upgrade Booth pad in open plaza (zero overlap!)
    const val UPGRADE_BOOTH_X = 7.4f
    const val UPGRADE_BOOTH_Y = 12.0f

    // Tractor barn depot drop point
    const val BARN_DEPOT_X = 14.8f
    const val BARN_DEPOT_Y = 7.6f

    // Well-spaced Customer Queue Spots along south side of counter (NO overlapping speech bubbles!)
    val CUSTOMER_QUEUE_SPOTS = listOf(
        Vec2(9.6f, 16.25f),
        Vec2(11.4f, 16.25f),
        Vec2(13.2f, 16.25f),
        Vec2(15.0f, 16.25f),
        Vec2(16.8f, 16.25f)
    )

    val CUSTOMER_SPAWN = Vec2(21.5f, 18.4f)
    val CUSTOMER_EXIT = Vec2(4.2f, 18.4f)

    // Lush perimeter cartoon trees framing the farm
    val TREE_POSITIONS = listOf(
        Vec2(2.2f, 3.8f), Vec2(4.6f, 2.8f), Vec2(8.6f, 2.6f), Vec2(12.6f, 2.4f),
        Vec2(19.6f, 3.4f), Vec2(22.0f, 5.6f), Vec2(22.4f, 9.2f), Vec2(22.2f, 14.2f),
        Vec2(2.0f, 8.6f), Vec2(1.8f, 13.5f), Vec2(2.4f, 17.8f), Vec2(5.4f, 20.2f),
        Vec2(9.6f, 20.5f), Vec2(14.2f, 20.5f), Vec2(18.6f, 20.2f), Vec2(21.6f, 18.8f)
    )

    // Cheerful wildflower clusters across meadow
    val FLOWER_POSITIONS = listOf(
        Vec2(4.0f, 8.6f), Vec2(10.5f, 4.4f), Vec2(19.2f, 7.6f), Vec2(6.8f, 18.2f),
        Vec2(11.8f, 19.0f), Vec2(16.4f, 18.8f), Vec2(20.2f, 13.8f), Vec2(4.2f, 12.6f),
        Vec2(13.6f, 9.2f), Vec2(8.8f, 18.6f)
    )

    fun createInitialStations(): MutableList<StationState> = mutableListOf(
        StationState(
            id = "egg_coop",
            name = "Tavuk Kümesi",
            kind = StationKind.PRODUCER,
            outputProduct = ProductType.EGG,
            worldX = 6.6f,
            worldY = 6.8f,
            pickupX = 9.1f,
            pickupY = 8.7f,
            baseCycleSeconds = 1.65f,
            maxOutputBuffer = 12,
            unlocked = true
        ),
        StationState(
            id = "wheat_field",
            name = "Buğday Tarlası",
            kind = StationKind.PRODUCER,
            outputProduct = ProductType.WHEAT,
            worldX = 4.9f,
            worldY = 15.2f,
            pickupX = 7.4f,
            pickupY = 15.0f,
            baseCycleSeconds = 1.9f,
            maxOutputBuffer = 12,
            unlocked = false
        ),
        StationState(
            id = "cow_pasture",
            name = "İnek Merası",
            kind = StationKind.PRODUCER,
            outputProduct = ProductType.MILK,
            worldX = 19.0f,
            worldY = 11.4f,
            pickupX = 16.4f,
            pickupY = 11.4f,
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
            worldX = 11.4f,
            worldY = 5.4f,
            dropoffX = 10.4f,
            dropoffY = 7.2f,
            pickupX = 12.5f,
            pickupY = 7.2f,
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
            worldX = 19.2f,
            worldY = 7.2f,
            dropoffX = 17.4f,
            dropoffY = 8.4f,
            pickupX = 19.1f,
            pickupY = 8.9f,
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
            worldX = 4.4f,
            worldY = 10.6f,
            dropoffX = 6.2f,
            dropoffY = 9.8f,
            pickupX = 6.2f,
            pickupY = 11.3f,
            baseCycleSeconds = 3.5f,
            maxOutputBuffer = 8,
            unlocked = false
        )
    )

    fun createCounterShelves(): MutableList<CounterShelf> = mutableListOf(
        CounterShelf(ProductType.EGG, 9.2f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.WHEAT, 10.7f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.MILK, 13.7f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.BREAD, 15.0f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.CHEESE, 16.2f, COUNTER_Y - 0.1f),
        CounterShelf(ProductType.CAKE, 17.4f, COUNTER_Y - 0.1f)
    )

    fun createUnlockPads(): MutableList<UnlockPad> = mutableListOf(
        UnlockPad(
            id = "pad_worker_1",
            label = "İşçi Ali",
            icon = "👷",
            worldX = 11.4f,
            worldY = 10.1f,
            totalCost = 50,
            targetKind = UnlockTargetKind.WORKER_COLLECTOR_1
        ),
        UnlockPad(
            id = "pad_wheat",
            label = "Buğday Tarlası",
            icon = "🌾",
            worldX = 7.4f,
            worldY = 15.0f,
            totalCost = 60,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "wheat_field"
        ),
        UnlockPad(
            id = "pad_cashier",
            label = "Kasiyer Ayşe",
            icon = "👩‍💼",
            worldX = 14.5f,
            worldY = 13.3f,
            totalCost = 90,
            targetKind = UnlockTargetKind.WORKER_CASHIER
        ),
        UnlockPad(
            id = "pad_cows",
            label = "İnek Merası",
            icon = "🐄",
            worldX = 16.4f,
            worldY = 11.4f,
            totalCost = 160,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "cow_pasture"
        ),
        UnlockPad(
            id = "pad_tractor",
            label = "Mini Traktör",
            icon = "🚜",
            worldX = 9.5f,
            worldY = 11.4f,
            totalCost = 220,
            targetKind = UnlockTargetKind.TRACTOR,
            prerequisiteId = "pad_wheat"
        ),
        UnlockPad(
            id = "pad_bakery",
            label = "Köy Fırını",
            icon = "🍞",
            worldX = 11.5f,
            worldY = 7.2f,
            totalCost = 350,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "bakery",
            prerequisiteId = "pad_wheat"
        ),
        UnlockPad(
            id = "pad_worker_2",
            label = "İşçi Zeynep",
            icon = "👩‍🌾",
            worldX = 14.6f,
            worldY = 9.9f,
            totalCost = 450,
            targetKind = UnlockTargetKind.WORKER_COLLECTOR_2,
            prerequisiteId = "pad_worker_1"
        ),
        UnlockPad(
            id = "pad_dairy",
            label = "Peynir Mandırası",
            icon = "🧀",
            worldX = 17.6f,
            worldY = 8.4f,
            totalCost = 700,
            targetKind = UnlockTargetKind.STATION,
            targetStationId = "dairy",
            prerequisiteId = "pad_cows"
        ),
        UnlockPad(
            id = "pad_patisserie",
            label = "Çiftlik Pastanesi",
            icon = "🎂",
            worldX = 6.2f,
            worldY = 10.6f,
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
            x = 11.4f,
            y = 10.1f,
            homeX = 11.4f,
            homeY = 10.1f,
            shirtColor = 0xFF1E88E5.toInt()
        ),
        WorkerState(
            id = "worker_ayse",
            name = "Ayşe",
            role = WorkerRole.CASHIER,
            unlocked = false,
            x = SELL_PAD_X + 0.65f,
            y = SELL_PAD_Y,
            homeX = SELL_PAD_X + 0.65f,
            homeY = SELL_PAD_Y,
            shirtColor = 0xFF2E7D32.toInt()
        ),
        WorkerState(
            id = "worker_zeynep",
            name = "Zeynep",
            role = WorkerRole.COLLECTOR,
            unlocked = false,
            x = 14.6f,
            y = 9.9f,
            homeX = 14.6f,
            homeY = 9.9f,
            shirtColor = 0xFF8E24AA.toInt()
        ),
        WorkerState(
            id = "worker_tractor",
            name = "Traktör",
            role = WorkerRole.TRACTOR,
            unlocked = false,
            x = 9.5f,
            y = 11.4f,
            homeX = BARN_DEPOT_X,
            homeY = BARN_DEPOT_Y,
            shirtColor = 0xFFD32F2F.toInt()
        )
    )

    fun createAmbientAnimals(): MutableList<AmbientAnimal> = mutableListOf(
        // Plump white chickens roaming fenced coop pen (4.8..8.3, 5.4..8.4)
        AmbientAnimal(false, 5.6f, 6.2f, 5.0f, 8.1f, 5.6f, 8.2f, waitTimer = 0.5f),
        AmbientAnimal(false, 7.1f, 6.6f, 5.0f, 8.1f, 5.6f, 8.2f, waitTimer = 1.2f),
        AmbientAnimal(false, 6.3f, 7.8f, 5.0f, 8.1f, 5.6f, 8.2f, waitTimer = 1.8f),
        AmbientAnimal(false, 7.7f, 7.5f, 5.0f, 8.1f, 5.6f, 8.2f, waitTimer = 0.9f),
        // Dairy cows grazing fenced green pasture (17.5..21.0, 9.8..13.2)
        AmbientAnimal(true, 18.2f, 10.5f, 17.6f, 20.8f, 10.0f, 13.0f, waitTimer = 1.5f),
        AmbientAnimal(true, 19.8f, 11.8f, 17.6f, 20.8f, 10.0f, 13.0f, waitTimer = 2.1f),
        AmbientAnimal(true, 18.5f, 12.6f, 17.6f, 20.8f, 10.0f, 13.0f, waitTimer = 0.7f)
    )

    fun clampPlayerPosition(x: Float, y: Float): Pair<Float, Float> {
        var cx = x.coerceIn(PLAYER_MIN_X, PLAYER_MAX_X)
        var cy = y.coerceIn(PLAYER_MIN_Y, PLAYER_MAX_Y)
        // Stay behind market counter barrier
        if (cx in (COUNTER_START_X - 0.5f)..(COUNTER_END_X + 0.5f) && cy > COUNTER_Y - 0.85f) {
            cy = COUNTER_Y - 0.85f
        }
        // Keep clear of barn footprint
        if (cx in 14.0f..17.6f && cy in 3.2f..6.2f) {
            cy = 6.2f
        }
        return cx to cy
    }
}
