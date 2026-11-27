package com.example.data

import com.example.model.BusinessSpec
import com.example.model.MissionSpec
import com.example.model.ProvinceId
import com.example.model.ProvinceSpec
import com.example.model.VehicleBodyType
import com.example.model.VehicleSpec

object GameCatalog {

    val radioStations = listOf(
        "Rádio Baixa FM — Marrabenta",
        "Marginal Beats — Pandza Mix",
        "Costa do Sol — Afro-Jazz",
        "Norte Vibes — Tufo & Ritmo"
    )

    val provinces: List<ProvinceSpec> = listOf(
        ProvinceSpec(
            id = ProvinceId.MAPUTO,
            name = "Maputo",
            cityTitle = "Baixa & Avenida Marginal",
            tagline = "Vida urbana, chapas, negócios e perseguições junto à Baía.",
            unlockRep = 0L,
            skyColorHex = 0xFFFF9E5E,
            groundColorHex = 0xFF3E4A3D,
            waterColorHex = 0xFF0E7C86,
            accentColorHex = 0xFFF59E0B
        ),
        ProvinceSpec(
            id = ProvinceId.GAZA,
            name = "Gaza",
            cityTitle = "Xai-Xai & Vale do Limpopo",
            tagline = "Estradas abertas, comércio agrícola e entregas rápidas.",
            unlockRep = 70L,
            skyColorHex = 0xFFFFB26B,
            groundColorHex = 0xFF4B5836,
            waterColorHex = 0xFF158078,
            accentColorHex = 0xFF10B981
        ),
        ProvinceSpec(
            id = ProvinceId.INHAMBANE,
            name = "Inhambane",
            cityTitle = "Tofo & Baía dos Coqueiros",
            tagline = "Praias douradas, turismo costeiro e corridas de txopela.",
            unlockRep = 170L,
            skyColorHex = 0xFFFF8C66,
            groundColorHex = 0xFF6B6244,
            waterColorHex = 0xFF06B6D4,
            accentColorHex = 0xFFF97316
        ),
        ProvinceSpec(
            id = ProvinceId.SOFALA,
            name = "Sofala",
            cityTitle = "Beira & Farol do Macuti",
            tagline = "Porto movimentado, avenidas costeiras e contratos urgentes.",
            unlockRep = 300L,
            skyColorHex = 0xFFE58C5A,
            groundColorHex = 0xFF3D4947,
            waterColorHex = 0xFF0F766E,
            accentColorHex = 0xFF38BDF8
        ),
        ProvinceSpec(
            id = ProvinceId.NAMPULA,
            name = "Nampula",
            cityTitle = "Capital do Norte & Feira",
            tagline = "Comércio intenso e rotas estratégicas pelo interior.",
            unlockRep = 460L,
            skyColorHex = 0xFFFF9A4D,
            groundColorHex = 0xFF5C4B3B,
            waterColorHex = 0xFF0D9488,
            accentColorHex = 0xFFFBBF24
        ),
        ProvinceSpec(
            id = ProvinceId.CABO_DELGADO,
            name = "Cabo Delgado",
            cityTitle = "Baía de Pemba & Wimbe",
            tagline = "Sobrevivência, exploração costeira e missões de alto risco.",
            unlockRep = 650L,
            skyColorHex = 0xFFFF7E5F,
            groundColorHex = 0xFF475447,
            waterColorHex = 0xFF0284C7,
            accentColorHex = 0xFFF43F5E
        )
    )

    val vehicles: List<VehicleSpec> = listOf(
        VehicleSpec(
            id = "chapa_100",
            name = "Chapa 100 Azul",
            subtitle = "Minibus clássico das rotas de Maputo",
            bodyType = VehicleBodyType.CHAPA,
            priceMzn = 0L,
            maxSpeed = 24f,
            acceleration = 14f,
            turnSpeed = 2.1f,
            primaryColorRgba = floatArrayOf(0.14f, 0.45f, 0.85f, 1f),
            secondaryColorRgba = floatArrayOf(0.95f, 0.96f, 0.98f, 1f)
        ),
        VehicleSpec(
            id = "txopela",
            name = "Txopela Turística",
            subtitle = "Ágil de 3 rodas ideal para becos e praias",
            bodyType = VehicleBodyType.TXOPELA,
            priceMzn = 2200L,
            maxSpeed = 21f,
            acceleration = 18f,
            turnSpeed = 2.9f,
            primaryColorRgba = floatArrayOf(0.96f, 0.68f, 0.08f, 1f),
            secondaryColorRgba = floatArrayOf(0.12f, 0.14f, 0.16f, 1f)
        ),
        VehicleSpec(
            id = "taxi_baixa",
            name = "Táxi da Baixa",
            subtitle = "Confortável e rápido pelas avenidas centrais",
            bodyType = VehicleBodyType.SEDAN,
            priceMzn = 4500L,
            maxSpeed = 30f,
            acceleration = 18f,
            turnSpeed = 2.4f,
            primaryColorRgba = floatArrayOf(0.08f, 0.65f, 0.52f, 1f),
            secondaryColorRgba = floatArrayOf(0.95f, 0.82f, 0.22f, 1f)
        ),
        VehicleSpec(
            id = "mota_zunga",
            name = "Mota Zunga 250",
            subtitle = "Velocidade pura para escapar ao trânsito",
            bodyType = VehicleBodyType.MOTO,
            priceMzn = 6800L,
            maxSpeed = 35f,
            acceleration = 24f,
            turnSpeed = 3.2f,
            primaryColorRgba = floatArrayOf(0.92f, 0.28f, 0.18f, 1f),
            secondaryColorRgba = floatArrayOf(0.18f, 0.19f, 0.21f, 1f)
        ),
        VehicleSpec(
            id = "marginal_gt",
            name = "Marginal GT",
            subtitle = "Coupé desportivo dourado de alto desempenho",
            bodyType = VehicleBodyType.COUPE,
            priceMzn = 14000L,
            maxSpeed = 43f,
            acceleration = 28f,
            turnSpeed = 2.6f,
            primaryColorRgba = floatArrayOf(0.98f, 0.62f, 0.05f, 1f),
            secondaryColorRgba = floatArrayOf(0.10f, 0.11f, 0.13f, 1f)
        )
    )

    val policeVehicle = VehicleSpec(
        id = "police_4x4",
        name = "Patrulha PRM",
        subtitle = "Viatura de perseguição",
        bodyType = VehicleBodyType.POLICE,
        priceMzn = 0L,
        maxSpeed = 31f,
        acceleration = 19f,
        turnSpeed = 2.4f,
        primaryColorRgba = floatArrayOf(0.94f, 0.96f, 0.99f, 1f),
        secondaryColorRgba = floatArrayOf(0.10f, 0.24f, 0.58f, 1f)
    )

    val trafficCars: List<VehicleSpec> = listOf(
        VehicleSpec(
            id = "traffic_silver",
            name = "Sedan Urbano",
            subtitle = "Trânsito",
            bodyType = VehicleBodyType.SEDAN,
            priceMzn = 0L,
            maxSpeed = 14f,
            acceleration = 10f,
            turnSpeed = 2f,
            primaryColorRgba = floatArrayOf(0.75f, 0.78f, 0.82f, 1f),
            secondaryColorRgba = floatArrayOf(0.22f, 0.25f, 0.29f, 1f)
        ),
        VehicleSpec(
            id = "traffic_chapa",
            name = "Chapa Local",
            subtitle = "Trânsito",
            bodyType = VehicleBodyType.CHAPA,
            priceMzn = 0L,
            maxSpeed = 12f,
            acceleration = 8f,
            turnSpeed = 1.8f,
            primaryColorRgba = floatArrayOf(0.20f, 0.55f, 0.82f, 1f),
            secondaryColorRgba = floatArrayOf(0.92f, 0.94f, 0.96f, 1f)
        ),
        VehicleSpec(
            id = "traffic_teal",
            name = "Compacto Tropical",
            subtitle = "Trânsito",
            bodyType = VehicleBodyType.COUPE,
            priceMzn = 0L,
            maxSpeed = 15f,
            acceleration = 10f,
            turnSpeed = 2.2f,
            primaryColorRgba = floatArrayOf(0.08f, 0.68f, 0.62f, 1f),
            secondaryColorRgba = floatArrayOf(0.14f, 0.16f, 0.18f, 1f)
        )
    )

    val businesses: List<BusinessSpec> = listOf(
        BusinessSpec(
            id = "banca_xipamanine",
            name = "Banca do Xipamanine",
            district = "Maputo • Mercado",
            description = "Venda de electrónica e acessórios com fluxo constante de clientes.",
            priceMzn = 3200L,
            incomeMzn = 650L
        ),
        BusinessSpec(
            id = "lavajato_marginal",
            name = "Lava-Jato da Marginal",
            district = "Maputo • Polana",
            description = "Ponto de paragem para táxis e carros desportivos junto à praia.",
            priceMzn = 6500L,
            incomeMzn = 1350L
        ),
        BusinessSpec(
            id = "frota_chapas",
            name = "Frota de Chapas Sul",
            district = "Maputo / Gaza",
            description = "Transporte interprovincial diário entre Maputo e Xai-Xai.",
            priceMzn = 12000L,
            incomeMzn = 2600L
        ),
        BusinessSpec(
            id = "pousada_tofo",
            name = "Pousada Sol do Tofo",
            district = "Inhambane • Praia",
            description = "Alojamento turístico à beira-mar com lucros de alto nível.",
            priceMzn = 22000L,
            incomeMzn = 4800L
        )
    )

    val missions: List<MissionSpec> = listOf(
        MissionSpec(
            id = "maputo_01",
            provinceId = ProvinceId.MAPUTO,
            title = "Regresso à Baixa",
            contactName = "Tio Armando",
            contactRole = "Comerciante do Mercado Central",
            briefing = "Nelson, bem-vindo de volta a Maputo! Preciso que leves esta encomenda até ao Mercado Central na Baixa para começar a fazer o teu nome.",
            objectiveHint = "Vai até ao farol dourado no Mercado Central",
            targetX = -32f,
            targetZ = -24f,
            radius = 7f,
            requiresVehicle = false,
            triggersPolice = false,
            timeLimitSec = 90,
            rewardMzn = 1800L,
            rewardRep = 35L
        ),
        MissionSpec(
            id = "maputo_02",
            provinceId = ProvinceId.MAPUTO,
            title = "Rota da Marginal",
            contactName = "Dona Celeste",
            contactRole = "Coordenadora de Chapas",
            briefing = "Os passageiros da Costa do Sol estão à espera! Entra no teu Chapa ou veículo e percorre a Avenida Marginal até ao ponto da praia antes do prazo.",
            objectiveHint = "Conduz até à zona norte da Avenida Marginal",
            targetX = 56f,
            targetZ = -48f,
            radius = 9f,
            requiresVehicle = true,
            triggersPolice = false,
            timeLimitSec = 75,
            rewardMzn = 3200L,
            rewardRep = 45L
        ),
        MissionSpec(
            id = "maputo_03",
            provinceId = ProvinceId.MAPUTO,
            title = "Carga da Ponte Katembe",
            contactName = "Sérgio",
            contactRole = "Despachante Portuário",
            briefing = "Há documentos urgentes no Porto sul com destino à saída para a Ponte! Cuidado: a patrulha está alerta na avenida.",
            objectiveHint = "Conduz até ao Terminal Sul evitando bloqueios",
            targetX = -56f,
            targetZ = 48f,
            radius = 9f,
            requiresVehicle = true,
            triggersPolice = true,
            timeLimitSec = 75,
            rewardMzn = 5200L,
            rewardRep = 80L
        ),
        MissionSpec(
            id = "gaza_01",
            provinceId = ProvinceId.GAZA,
            title = "Estrada do Limpopo",
            contactName = "Mateus",
            contactRole = "Produtor Agrícola",
            briefing = "Em Xai-Xai o negócio move-se rápido. Entrega estas peças de tractor no armazém leste antes que fechem os portões.",
            objectiveHint = "Entrega as peças no armazém de Gaza",
            targetX = 48f,
            targetZ = 24f,
            radius = 9f,
            requiresVehicle = true,
            triggersPolice = false,
            timeLimitSec = 80,
            rewardMzn = 6800L,
            rewardRep = 100L
        ),
        MissionSpec(
            id = "inhambane_01",
            provinceId = ProvinceId.INHAMBANE,
            title = "Expresso do Tofo",
            contactName = "Kátia",
            contactRole = "Guia Turística",
            briefing = "Chegou um grupo de turistas para o pôr-do-sol! Leva-os rapidamente pela estrada costeira até ao miradouro da praia.",
            objectiveHint = "Conduz até ao miradouro costeiro de Inhambane",
            targetX = 56f,
            targetZ = 0f,
            radius = 9f,
            requiresVehicle = true,
            triggersPolice = false,
            timeLimitSec = 70,
            rewardMzn = 8500L,
            rewardRep = 130L
        ),
        MissionSpec(
            id = "sofala_01",
            provinceId = ProvinceId.SOFALA,
            title = "Farol do Macuti",
            contactName = "Capitão Lemos",
            contactRole = "Logística da Beira",
            briefing = "Um carregamento prioritário precisa de chegar ao Farol do Macuti. A patrulha está a fiscalizar excesso de velocidade!",
            objectiveHint = "Atravessa a cidade da Beira até ao ponto leste",
            targetX = 56f,
            targetZ = -48f,
            radius = 9f,
            requiresVehicle = true,
            triggersPolice = true,
            timeLimitSec = 65,
            rewardMzn = 11500L,
            rewardRep = 165L
        ),
        MissionSpec(
            id = "nampula_01",
            provinceId = ProvinceId.NAMPULA,
            title = "Negócio do Norte",
            contactName = "Ibrahim",
            contactRole = "Empresário de Nampula",
            briefing = "As rotas comerciais do norte exigem precisão. Recolhe o contrato no centro financeiro e leva-o ao posto oeste.",
            objectiveHint = "Chega ao posto comercial oeste de Nampula",
            targetX = -56f,
            targetZ = -48f,
            radius = 9f,
            requiresVehicle = true,
            triggersPolice = false,
            timeLimitSec = 70,
            rewardMzn = 14500L,
            rewardRep = 200L
        ),
        MissionSpec(
            id = "cabo_01",
            provinceId = ProvinceId.CABO_DELGADO,
            title = "Operação Baía de Pemba",
            contactName = "Comandante Rosa",
            contactRole = "Rede Comunitária",
            briefing = "A missão final de expansão: transporta geradores e mantimentos pela marginal de Pemba sob pressão máxima!",
            objectiveHint = "Conduz até à Baía de Pemba sob perseguição",
            targetX = 56f,
            targetZ = 48f,
            radius = 10f,
            requiresVehicle = true,
            triggersPolice = true,
            timeLimitSec = 65,
            rewardMzn = 22000L,
            rewardRep = 300L
        )
    )

    fun provinceById(id: String): ProvinceSpec =
        provinces.firstOrNull { it.id.key == id } ?: provinces.first()

    fun vehicleById(id: String): VehicleSpec =
        vehicles.firstOrNull { it.id == id } ?: vehicles.first()
}
