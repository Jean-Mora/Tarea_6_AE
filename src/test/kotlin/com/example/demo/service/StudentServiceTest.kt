package com.example.demo.service

import com.example.demo.dto.StudentRequest
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.StudentNotFoundException
import com.example.demo.entity.Student
import com.example.demo.repository.StudentRepository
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
class StudentServiceTest {

    @Mock
    private lateinit var studentRepository: StudentRepository

    @InjectMocks
    private lateinit var studentService: StudentService

    // Test para createStudent
    @Test
    fun `createStudent returns response when name is not blank`() {
        // Arrange
        val request = StudentRequest(name = "Draco Malfoy", email = "draco@hogwarts.com")
        val student = Student(id = 1L, name = "Draco Malfoy", email = "draco@hogwarts.com")
        `when`(studentRepository.save(any(Student::class.java))).thenReturn(student)

        // Act
        val response = studentService.createStudent(request)

        // Assert
        assertNotNull(response)
        assertEquals("Draco Malfoy", response.name)
    }

    @Test
    fun `createStudent throws BlankMesaggeException when name is blank`() {
        // Arrange
        val request = StudentRequest(name = " ", email = "blank@hogwarts.com")

        // Act & Assert
        assertThrows<BlankMesaggeException> {
            studentService.createStudent(request)
        }
    }

    // Test para getStudentById
    @Test
    fun `getStudentById returns student when found`() {
        // Arrange
        val student = Student(id = 1L, name = "Luna Lovegood", email = "luna@hogwarts.com")
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))

        // Act
        val response = studentService.getStudentById(1L)

        // Assert
        assertNotNull(response)
        assertEquals("Luna Lovegood", response.name)
    }

    @Test
    fun `getStudentById throws StudentNotFoundException when not found`() {
        // Arrange
        `when`(studentRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows<StudentNotFoundException> {
            studentService.getStudentById(99L)
        }
    }

    // Test para getAllStudents
    @Test
    fun `getAllStudents returns list of students`() {
        // Arrange
        val student = Student(id = 1L, name = "Neville Longbottom", email = "neville@hogwarts.com")
        `when`(studentRepository.findAll()).thenReturn(listOf(student))

        // Act
        val response = studentService.getAllStudents()

        // Assert
        assertEquals(1, response.size)
        assertEquals("Neville Longbottom", response[0].name)
    }

    // Test para updateStudent
    @Test
    fun `updateStudent updates student when found and name is not blank`() {
        // Arrange
        val request = StudentRequest(name = "Ginny Weasley (Updated)", email = "ginny.updated@hogwarts.com")
        val student = Student(id = 1L, name = "Ginny Weasley", email = "ginny@hogwarts.com")
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))

        // Act
        val response = studentService.updateStudent(1L, request)

        // Assert
        assertEquals("Ginny Weasley (Updated)", response.name)
        assertEquals("ginny.updated@hogwarts.com", response.email)
    }

    @Test
    fun `updateStudent throws StudentNotFoundException when not found`() {
        // Arrange
        val request = StudentRequest(name = "Valid Name", email = "valid@email.com")
        `when`(studentRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows<StudentNotFoundException> {
            studentService.updateStudent(99L, request)
        }
    }

    @Test
    fun `updateStudent throws BlankMesaggeException when name is blank`() {
        // Arrange
        val request = StudentRequest(name = "", email = "blank@email.com")
        // No se necesita `when` porque la validación ocurre antes de llamar al repositorio
        
        // Act & Assert
        assertThrows<BlankMesaggeException> {
            studentService.updateStudent(1L, request)
        }
    }

    // Test para deleteStudent
    @Test
    fun `deleteStudent calls repository when student exists`() {
        // Arrange
        `when`(studentRepository.existsById(1L)).thenReturn(true)

        // Act
        studentService.deleteStudent(1L)

        // Assert
        verify(studentRepository, times(1)).deleteById(1L)
    }

    @Test
    fun `deleteStudent throws StudentNotFoundException when not found`() {
        // Arrange
        `when`(studentRepository.existsById(99L)).thenReturn(false)

        // Act & Assert
        assertThrows<StudentNotFoundException> {
            studentService.deleteStudent(99L)
        }
        verify(studentRepository, never()).deleteById(99L)
    }
}
