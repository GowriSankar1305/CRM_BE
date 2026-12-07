package com.gowrisankar.crm.authservice.service.impl;

import java.util.Objects;
import java.util.function.Function;

import com.gowrisankar.crm.authservice.dto.AddressDto;
import com.gowrisankar.crm.authservice.dto.KeyCloakUserDto;
import com.gowrisankar.crm.authservice.entity.AddressEntity;
import com.gowrisankar.crm.authservice.enums.UserStatusEnum;
import com.gowrisankar.crm.authservice.service.KeyCloakUserService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.gowrisankar.crm.authservice.dto.CrmUserDto;
import com.gowrisankar.crm.authservice.dto.SuccessResponseDto;
import com.gowrisankar.crm.authservice.entity.CrmUserEntity;
import com.gowrisankar.crm.authservice.exception.InternalSystemException;
import com.gowrisankar.crm.authservice.repository.UserRepository;
import com.gowrisankar.crm.authservice.repository.UserRoleRepository;
import com.gowrisankar.crm.authservice.service.UserService;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final UserRoleRepository userRoleRepository;
	private final PasswordEncoder passwordEncoder;
	private final KeyCloakUserService  keyCloakUserService;

	public UserServiceImpl(UserRepository userRepository, 
						   PasswordEncoder passwordEncoder,
						   UserRoleRepository userRoleRepository,
						   KeyCloakUserService keyCloakUserService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.userRoleRepository = userRoleRepository;
		this.keyCloakUserService = keyCloakUserService;
	}

	@Override
	@Transactional
	public SuccessResponseDto registerUser(CrmUserDto userDto) {
		log.info("Registering user details: {}", userDto);
		KeyCloakUserDto  keyCloakUserDto = new KeyCloakUserDto();
		keyCloakUserDto.setEmail(userDto.getEmailId());
		keyCloakUserDto.setFirstName(userDto.getFirstName());
		keyCloakUserDto.setLastName(userDto.getLastName());
		keyCloakUserDto.setUsername(userDto.getUserName());
		keyCloakUserDto.setPassword(userDto.getPassword());
		log.info("Creating user in Keycloak: {}", keyCloakUserDto);
		String keyCloakUserId = this.keyCloakUserService.createUser(keyCloakUserDto);
		CrmUserEntity userEntity = this.toEntity().apply(userDto);
		userEntity.setKeycloakId(keyCloakUserId);
		log.info("Saving user in database: {}", userEntity.getKeycloakId());
		userEntity = this.userRepository.save(userEntity);
		log.info("User registered: {}", userEntity.getUserId());
		if(userEntity.getUserId() == null)	{
			throw new InternalSystemException("Failed to register user");
		}
		return new SuccessResponseDto("User registered successfully");
	}

	@Override
	public CrmUserDto getUserByEmail(String emailId) {
		return this.toDto().apply(
				this.userRepository.findByEmail(emailId));
	}

	@Override
	public CrmUserDto getUserById(Long userId) {
		return this.toDto().apply(
				this.userRepository.findById(userId).orElse(null));
	}

	@Override
	public Function<CrmUserDto, CrmUserEntity> toEntity() {
		return dto -> {
			CrmUserEntity entity = new CrmUserEntity();
			entity.setEmail(dto.getEmailId());
			entity.setMobileNo(dto.getMobileNo());
			entity.setDateOfBirth(dto.getDateOfBirth());
			entity.setUsername(dto.getUserName());
			entity.setUserStatus(UserStatusEnum.ACTIVE);
            if(Objects.nonNull(dto.getAddressDto()))    {
                var addressEntity = new AddressEntity();
                var addressDto = dto.getAddressDto();
                addressEntity.setCity(addressDto.getCity());
                addressEntity.setCountry(addressDto.getCountry());
                addressEntity.setStreet(addressDto.getStreet());
                addressEntity.setState(addressDto.getState());
                addressEntity.setZipCode(addressDto.getZipCode());
                entity.setAddress(addressEntity);
            }
			return entity;
		};
	}

	@Override
	public Function<CrmUserEntity, CrmUserDto> toDto() {
		return entity -> {
			CrmUserDto dto = new CrmUserDto();
			dto.setUserId(entity.getUserId().toString());
			dto.setEmailId(entity.getEmail());
			dto.setMobileNo(entity.getMobileNo());
			dto.setDateOfBirth(entity.getDateOfBirth());
			dto.setUserName(entity.getUsername());
			dto.setUserStatus(entity.getUserStatus().toString());
            if(Objects.nonNull(entity.getAddress()))    {
                var addressDto = new AddressDto();
                var addressEntity = entity.getAddress();
                addressDto.setCity(addressEntity.getCity());
                addressDto.setCountry(addressEntity.getCountry());
                addressDto.setStreet(addressEntity.getStreet());
                addressDto.setCountry(addressEntity.getCountry());
                addressDto.setState(addressEntity.getState());
                addressDto.setZipCode(addressEntity.getZipCode());
                dto.setAddressDto(addressDto);
            }
			return dto;
		};
	}

}
