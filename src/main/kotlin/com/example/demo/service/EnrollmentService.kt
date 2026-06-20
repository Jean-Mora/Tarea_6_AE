package com.example.demo.service

import com.example.demo.Mappers.toEntity
import com.example.demo.Mappers.toResponse
import com.example.demo.dto.EnrollmentRequest
import com.example.demo.dto.EnrollmentResponse
import com.example.demo.dto.EnrollmentStatusUpdateRequest
import com.example.demo.exceptions.EnrollmentNotFoundException
import com.example.demo.exceptions.StudentNotFoundException
import com.example.demo.exceptions.SubjectNotFoundException
import com.example.demo.repository.EnrollmentRepository
import com.example.demo.repository.StudentRepository
import com.example.demo.repository.SubjectRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class EnrollmentService(
    private val enrollmentRepository: EnrollmentRepository,
    private val studentRepository: StudentRepository,
    private val subjectRepository: SubjectRepository
) {

    fun createEnrollment(request: EnrollmentRequest): EnrollmentResponse {
        val student = studentRepository.findById(request.studentId)
            .orElseThrow { StudentNotFoundException("No se encontró el estudiante con ID: ${request.studentId}") }
        val subject = subjectRepository.findById(request.subjectId)
            .orElseThrow { SubjectNotFoundException("No se encontró la materia con ID: ${request.subjectId}") }
        val enrollment = request.toEntity(student, subject)
        val savedEnrollment = enrollmentRepository.save(enrollment)
        return savedEnrollment.toResponse()
    }

    fun getAllEnrollments(): List<EnrollmentResponse> {
        return enrollmentRepository.findAll().map { it.toResponse() }
    }

    fun getEnrollmentById(id: Long): EnrollmentResponse {
        val enrollment = enrollmentRepository.findById(id)
            .orElseThrow { EnrollmentNotFoundException("No se encontró la matrícula con ID: $id") }
        return enrollment.toResponse()
    }

    @Transactional
    fun updateEnrollmentStatus(id: Long, request: EnrollmentStatusUpdateRequest): EnrollmentResponse {
        val enrollment = enrollmentRepository.findById(id)
            .orElseThrow { EnrollmentNotFoundException("No se encontró la matrícula con ID: $id") }
        
        enrollment.status = request.status
        
        return enrollment.toResponse()
    }

    fun deleteEnrollment(id: Long) {
        if (!enrollmentRepository.existsById(id)) {
            throw EnrollmentNotFoundException("No se encontró la matrícula con ID: $id")
        }
        enrollmentRepository.deleteById(id)
    }
}