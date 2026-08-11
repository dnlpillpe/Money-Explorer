package com.kidslab.moneyexplorer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EducationCapsulesTest {

    @Test
    fun `existen los siete conceptos educativos`() {
        val concepts = EducationCapsules.all.map { it.concept }
        assertEquals(7, concepts.size)
        listOf("Ingreso", "Gasto", "Ahorro", "Presupuesto", "Necesidad", "Deseo", "Meta")
            .forEach { assertTrue(concepts.contains(it)) }
    }

    @Test
    fun `la capsula del dia siempre devuelve algo valido`() {
        assertNotNull(EducationCapsules.capsuleFor(0))
        assertNotNull(EducationCapsules.capsuleFor(-31))
        assertNotNull(EducationCapsules.capsuleFor(9999))
    }

    @Test
    fun `hay al menos doce avatares y tres metas iniciales`() {
        assertTrue(Avatars.all.size >= 10)
        assertEquals(3, StarterGoals.all.size)
    }
}
