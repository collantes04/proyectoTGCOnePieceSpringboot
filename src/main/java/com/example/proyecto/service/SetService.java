package com.example.proyecto.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.proyecto.dto.SetDTO;
import com.example.proyecto.models.Carta;
import com.example.proyecto.models.Setc;
import com.example.proyecto.repository.SetRepository;

@Service 
public class SetService {

    private final SetRepository setRep;

    public SetService(SetRepository setRep){
        this.setRep = setRep;
    }

    public String crearSet(Setc set){
        setRep.save(set);
        return "Set de cartas creado con exito";
    }

    public List<Setc> getSet(){
        return setRep.findAll();
    }

    public SetDTO getCardSet(String setId){
        Setc set = setRep.findById(setId).orElseThrow();

        return new SetDTO(set.getSetId(), set.getNombreSet(), set.getCartasSet());
    }

    public boolean borrarSet(String setId){
        return setRep.deleteBySetId(setId);
    }
}
