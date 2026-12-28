package com.ecommerce.sb_ecomm.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserInfoResponse {
    private Long id;
    private String jwtToken;
    private List<String>roles;
    private String userName;

    public UserInfoResponse(Long id,String userName,List<String>roles){
        this.id=id;
        this.userName=userName;
        this.roles=roles;
    }

}
