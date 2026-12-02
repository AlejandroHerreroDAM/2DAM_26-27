package ui;

import common.Constants;
import domain.exceptions.AppError;
import domain.exceptions.DatabaseError;
import domain.model.DoctorDTO;
import domain.service.DoctorService;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DoctorUI {
    private final DoctorService doctorService;

    @Inject
    public DoctorUI(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    public List<DoctorDTO> getDoctors(){
        List<DoctorDTO> doctors= new ArrayList<>();
       try {doctors = doctorService.getDoctors();}
       catch (DatabaseError dbe){
           Logger.getLogger(DoctorUI.class.getName()).log(Level.SEVERE, null, dbe);
       }catch (Exception e){
           Logger.getLogger(DoctorUI.class.getName()).log(Level.SEVERE, null, e);
           throw new AppError(Constants.APP_ERROR);
       }return doctors;
    }
}
