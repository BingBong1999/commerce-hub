package com.commercehub.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 사용자 인증 정보를 저장하는 Entity
 *
 * 1. 사용자 ID 저장
 * 2. 암호화된 비밀번호 저장
 * 3. 사용자 권한 저장
 */
@Entity
@Getter
@NoArgsConstructor
@Table(name = "user")
public class AuthUser {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false)
    private String password;

}