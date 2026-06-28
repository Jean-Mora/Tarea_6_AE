package com.example.demo.service

import com.example.demo.dto.SubjectRequest
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.ProfessorNotFoundException
import com.example.demo.exceptions.SubjectNotFoundException
import com.example.demo.entity.Professor
import com.example.demo.entity.Subject
import com.example.demo.repository.ProfessorRepository
import com.example.demo.repository.SubjectRepository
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
class SubjectServiceTest {

    @Mock
    private lateinit var subjectRepository: SubjectRepository
    @Mock
    private lateinit var professorRepository: ProfessorRepository

    @InjectMocks
    private lateinit var subjectService: SubjectService
    
    private val dummyProfessor = Professor(id = 1L, name = "Dummy Prof", email = "dummy@prof.com")
    private val dummySubject = Subject(id = 1L, name = "Dummy Subject", code = "D101", professor = dummyProfessor)


    @Test
    fun `createSubject returns response when data is valid`() {
        val professor = Professor(id = 1L, name = "Filius Flitwick", email = "flitwick@hogwarts.com")
        val request = SubjectRequest(name = "Charms", code = "CH101", professorId = 1L)
        val subject = Subject(id = 1L, name = "Charms", code = "CH101", professor = professor)
        
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))
        `when`(subjectRepository.save(any(Subject::class.java))).thenReturn(subject)

        val response = subjectService.createSubject(request)

        assertNotNull(response)
    }

    @Test
    fun `createSubject throws BlankMesaggeException when name is blank`() {
        val request = SubjectRequest(name = "", code = "CH101", professorId = 1L)
        // No se necesita `when` para el profesor si la validación del nombre falla primero

        assertThrows<BlankMesaggeException> {
            subjectService.createSubject(request)
        }
    }

    @Test
    fun `createSubject throws ProfessorNotFoundException when professor does not exist`() {
        val request = SubjectRequest(name = "Charms", code = "CH101", professorId = 99L)
        `when`(professorRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<ProfessorNotFoundException> {
            subjectService.createSubject(request)
        }
    }

    @Test
    fun `getAllSubjects returns list of subjects`() {
        `when`(subjectRepository.findAll()).thenReturn(listOf(dummySubject))

        val response = subjectService.getAllSubjects()

        assertFalse(response.isEmpty())
    }

    @Test
    fun `getSubjectById returns subject when found`() {
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.of(dummySubject))

        val response = subjectService.getSubjectById(1L)

        assertNotNull(response)
    }

    @Test
    fun `getSubjectById throws SubjectNotFoundException when not found`() {
        `when`(subjectRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<SubjectNotFoundException> {
            subjectService.getSubjectById(99L)
        }
    }

    @Test
    fun `updateSubject updates subject when data is valid`() {
        val updatedProfessor = Professor(id = 2L, name = "Firenze", email = "firenze@hogwarts.com")
        val request = SubjectRequest(name = "Divination (Updated)", code = "DV102", professorId = 2L)
        
        `when`(professorRepository.findById(2L)).thenReturn(Optional.of(updatedProfessor))
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.of(dummySubject))

        val response = subjectService.updateSubject(1L, request)

        assertNotNull(response)
    }

    @Test
    fun `updateSubject throws SubjectNotFoundException when subject not found`() {
        val request = SubjectRequest(name = "Valid Name", code = "V101", professorId = 1L)
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(dummyProfessor))
        `when`(subjectRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<SubjectNotFoundException> {
            subjectService.updateSubject(99L, request)
        }
    }
    
    @Test
    fun `deleteSubject calls repository when subject exists`() {
        `when`(subjectRepository.existsById(1L)).thenReturn(true)

        subjectService.deleteSubject(1L)

        verify(subjectRepository, times(1)).deleteById(1L)
    }

    @Test
    fun `deleteSubject throws SubjectNotFoundException when not found`() {
        `when`(subjectRepository.existsById(99L)).thenReturn(false)

        assertThrows<SubjectNotFoundException> {
            subjectService.deleteSubject(99L)
        }
        verify(subjectRepository, never()).deleteById(99L)
    }
}
