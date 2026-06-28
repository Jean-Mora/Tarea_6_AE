package com.example.demo.service

import com.example.demo.dto.ProfessorRequest
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.ProfessorNotFoundException
import com.example.demo.entity.Professor
import com.example.demo.repository.ProfessorRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class ProfessorServiceTest {

    @Mock
    private lateinit var professorRepository: ProfessorRepository

    @InjectMocks
    private lateinit var professorService: ProfessorService

    // Test para createProfessor
    @Test
    fun `createProfessor returns response when name is not blank`() {
        // Arrange
        val request = ProfessorRequest(name = "Albus Dumbledore", email = "dumbledore@hogwarts.com")
        val professor = Professor(id = 1L, name = "Albus Dumbledore", email = "dumbledore@hogwarts.com")
        `when`(professorRepository.save(any(Professor::class.java))).thenReturn(professor)

        // Act
        val response = professorService.createProfessor(request)

        // Assert
        assertNotNull(response)
        assertEquals("Albus Dumbledore", response.name)
    }

    @Test
    fun `createProfessor throws BlankMesaggeException when name is blank`() {
        // Arrange
        val request = ProfessorRequest(name = "", email = "blank@hogwarts.com")

        // Act & Assert
        assertThrows<BlankMesaggeException> {
            professorService.createProfessor(request)
        }
    }

    // Test para getAllProfessors
    @Test
    fun `getAllProfessors returns list of professors`() {
        // Arrange
        val professor = Professor(id = 1L, name = "Minerva McGonagall", email = "mcgonagall@hogwarts.com")
        `when`(professorRepository.findAll()).thenReturn(listOf(professor))

        // Act
        val response = professorService.getAllProfessors()

        // Assert
        assertEquals(1, response.size)
        assertEquals("Minerva McGonagall", response[0].name)
    }

    // Test para getProfessorById
    @Test
    fun `getProfessorById returns professor when found`() {
        // Arrange
        val professor = Professor(id = 1L, name = "Severus Snape", email = "snape@hogwarts.com")
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))

        // Act
        val response = professorService.getProfessorById(1L)

        // Assert
        assertNotNull(response)
        assertEquals("Severus Snape", response.name)
    }

    @Test
    fun `getProfessorById throws ProfessorNotFoundException when not found`() {
        // Arrange
        `when`(professorRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows<ProfessorNotFoundException> {
            professorService.getProfessorById(99L)
        }
    }

    // Test para updateProfessor
    @Test
    fun `updateProfessor updates professor when found and name is not blank`() {
        // Arrange
        val request = ProfessorRequest(name = "Remus Lupin (Updated)", email = "lupin.updated@hogwarts.com")
        val professor = Professor(id = 1L, name = "Remus Lupin", email = "lupin@hogwarts.com")
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))

        // Act
        val response = professorService.updateProfessor(1L, request)

        // Assert
        assertEquals("Remus Lupin (Updated)", response.name)
        assertEquals("lupin.updated@hogwarts.com", response.email)
    }

    @Test
    fun `updateProfessor throws ProfessorNotFoundException when not found`() {
        // Arrange
        val request = ProfessorRequest(name = "Valid Name", email = "valid@email.com")
        `when`(professorRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows<ProfessorNotFoundException> {
            professorService.updateProfessor(99L, request)
        }
    }

    @Test
    fun `updateProfessor throws BlankMesaggeException when name is blank`() {
        // Arrange
        val request = ProfessorRequest(name = " ", email = "blank@email.com")
        // No se necesita `when` porque la validación ocurre antes de llamar al repositorio
        
        // Act & Assert
        assertThrows<BlankMesaggeException> {
            professorService.updateProfessor(1L, request)
        }
    }

    // Test para deleteProfessor
    @Test
    fun `deleteProfessor calls repository when professor exists`() {
        // Arrange
        `when`(professorRepository.existsById(1L)).thenReturn(true)

        // Act
        professorService.deleteProfessor(1L)

        // Assert
        verify(professorRepository, times(1)).deleteById(1L)
    }

    @Test
    fun `deleteProfessor throws ProfessorNotFoundException when not found`() {
        // Arrange
        `when`(professorRepository.existsById(99L)).thenReturn(false)

        // Act & Assert
        assertThrows<ProfessorNotFoundException> {
            professorService.deleteProfessor(99L)
        }
        verify(professorRepository, never()).deleteById(99L)
    }
}
