package domain.service;

import dao.interfaces.DoctorRepository;
import dao.model.Doctor;
import dao.repositories.JDBC.JDBCDoctorRepository;
import domain.mappers.DoctorDTOMapper;
import domain.model.DoctorDTO;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DoctorDTOMapper doctorMapper;

    @Inject
    public DoctorService(DoctorRepository doctorRepository, DoctorDTOMapper doctorMapper){
        this.doctorRepository = doctorRepository;
        this.doctorMapper = doctorMapper;
    }

    public List<DoctorDTO> getDoctors(){
        List<Doctor> doctors = doctorRepository.getAll();
        List<DoctorDTO> doctorsDTO = new ArrayList<>();
        for (Doctor doctor : doctors) {
            DoctorDTO doctorDTO = doctorMapper.entityToDto(doctor);
            doctorsDTO.add(doctorDTO);
        }
        return doctorsDTO;
    }
}
