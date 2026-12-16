package org.hospitalspringclient.domain.mappers;


import org.hospitalspringclient.dao.model.Credential;
import org.hospitalspringclient.domain.model.CredentialDTO;

public class CredentialDTOMapper {
    public Credential dtoToEntity(CredentialDTO credentialDTO){
        return new Credential(
                0,
                credentialDTO.getUsername(),
                credentialDTO.getPassword(),
                0,
                0
        );
    }

    public CredentialDTO entityToDto(Credential credential){
        return new CredentialDTO(
                credential.getUsername(),
                credential.getPassword()
        );
    }


}
