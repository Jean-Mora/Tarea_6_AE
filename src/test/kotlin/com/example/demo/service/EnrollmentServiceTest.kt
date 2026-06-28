package com.example.demo.service

import com.example.demo.Mappers.toResponse
import com.example.demo.dto.EnrollmentRequest
import com.example.demo.dto.EnrollmentStatusUpdateRequest
import com.example.demo.exceptions.EnrollmentNotFoundException
import com.example.demo.exceptions.StudentNotFoundException
import com.example.demo.exceptions.SubjectNotFoundException
import com.example.demo.entity.Enrollment
import com.example.demo.entity.Student
import com.example.demo.entity.Subject
import com.example.demo.entity.Professor
import com.example.demo.repository.EnrollmentRepository
import com.example.demo.repository.StudentRepository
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
class EnrollmentServiceTest {

    @Mock
    private lateinit var enrollmentRepository: EnrollmentRepository
    @Mock
    private lateinit var studentRepository: StudentRepository
    @Mock
    private lateinit var subjectRepository: SubjectRepository

    @InjectMocks
    private lateinit var enrollmentService: EnrollmentService

    private val dummyProfessor = Professor(id = 1L, name = "Dummy Prof", email = "dummy@prof.com")

    @Test
    fun `createEnrollment returns response when student and subject exist`() {
        val student = Student(id = 1L, name = "Harry", email = "harry@hogwarts.com")
        val subject = Subject(id = 1L, name = "Potions", code = "P101", professor = dummyProfessor)
        val request = EnrollmentRequest(studentId = 1L, subjectId = 1L)
        val enrollment = Enrollment(id = 1L, student = student, subject = subject, status = "ENROLLED")
        
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.of(subject))
        `when`(enrollmentRepository.save(any(Enrollment::class.java))).thenReturn(enrollment)

        val response = enrollmentService.createEnrollment(request)

        assertNotNull(response)
        assertEquals(1L, response.id)
    }

    @Test
    fun `createEnrollment throws StudentNotFoundException when student does not exist`() {
        val request = EnrollmentRequest(studentId = 99L, subjectId = 1L)
        `when`(studentRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<StudentNotFoundException> {
            enrollmentService.createEnrollment(request)
        }
    }

    @Test
    fun `createEnrollment throws SubjectNotFoundException when subject does not exist`() {
        val student = Student(id = 1L, name = "Harry", email = "harry@hogwarts.com")
        val request = EnrollmentRequest(studentId = 1L, subjectId = 99L)
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))
        `when`(subjectRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<SubjectNotFoundException> {
            enrollmentService.createEnrollment(request)
        }
    }

    @Test
    fun `getAllEnrollments returns list of enrollments`() {
        val student = Student(id = 1L, name = "Harry", email = "harry@hogwarts.com")
        val subject = Subject(id = 1L, name = "Potions", code = "P101", professor = dummyProfessor)
        val enrollment = Enrollment(id = 1L, student = student, subject = subject, status = "ENROLLED")
        `when`(enrollmentRepository.findAll()).thenReturn(listOf(enrollment))

        val response = enrollmentService.getAllEnrollments()

        assertEquals(1, response.size)
    }

    @Test
    fun `getEnrollmentById returns enrollment when found`() {
        val student = Student(id = 1L, name = "Harry", email = "harry@hogwarts.com")
        val subject = Subject(id = 1L, name = "Potions", code = "P101", professor = dummyProfessor)
        val enrollment = Enrollment(id = 1L, student = student, subject = subject, status = "ENROLLED")
        `when`(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment))

        val response = enrollmentService.getEnrollmentById(1L)

        assertNotNull(response)
    }

    @Test
    fun `getEnrollmentById throws EnrollmentNotFoundException when not found`() {
        `when`(enrollmentRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<EnrollmentNotFoundException> {
            enrollmentService.getEnrollmentById(99L)
        }
    }

    @Test
    fun `updateEnrollmentStatus updates status when enrollment exists`() {
        val student = Student(id = 1L, name = "Harry", email = "harry@hogwarts.com")
        val subject = Subject(id = 1L, name = "Potions", code = "P101", professor = dummyProfessor)
        val enrollment = Enrollment(id = 1L, student = student, subject = subject, status = "ENROLLED")
        val request = EnrollmentStatusUpdateRequest(status = "COMPLETED")

        `when`(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment))

        val response = enrollmentService.updateEnrollmentStatus(1L, request)

        assertEquals("COMPLETED", response.status)
    }

    @Test
    fun `updateEnrollmentStatus throws EnrollmentNotFoundException when not found`() {
        val request = EnrollmentStatusUpdateRequest(status = "COMPLETED")
        `when`(enrollmentRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows<EnrollmentNotFoundException> {
            enrollmentService.updateEnrollmentStatus(99L, request)
        }
    }

    @Test
    fun `deleteEnrollment calls repository when enrollment exists`() {
        `when`(enrollmentRepository.existsById(1L)).thenReturn(true)
        
        enrollmentService.deleteEnrollment(1L)

        verify(enrollmentRepository, times(1)).deleteById(1L)
    }

    @Test
    fun `deleteEnrollment throws EnrollmentNotFoundException when not found`() {
        `when`(enrollmentRepository.existsById(99L)).thenReturn(false)

        assertThrows<EnrollmentNotFoundException> {
            enrollmentService.deleteEnrollment(99L)
        }
        verify(enrollmentRepository, never()).deleteById(99L)
    }
}
