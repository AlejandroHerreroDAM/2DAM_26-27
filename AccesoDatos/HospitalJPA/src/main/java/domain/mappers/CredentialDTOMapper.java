package domain.mappers;

import dao.model.Credential;
import domain.model.CredentialDTO;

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
