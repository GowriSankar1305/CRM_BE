package com.gowrisankar.crm.authservice.entity;

import com.gowrisankar.crm.authservice.constants.AppConstants;
import com.gowrisankar.crm.authservice.constants.DBSequence;
import com.gowrisankar.crm.authservice.constants.DBTable;
import com.gowrisankar.crm.authservice.enums.UserStatusEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = DBTable.USER, schema = AppConstants.DB_SCHEMA)
public class CrmUserEntity extends AuditEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
	@SequenceGenerator(name = "user_seq",
			sequenceName = DBSequence.USER_SEQ,schema = AppConstants.DB_SCHEMA)
	@Column(name = "user_id")
	private Long userId;
	@Column(name = "keycloak_id")
	private String keycloakId;
	@Column(name = "mobile_no")
	private String mobileNo;
	@Column(name = "date_of_birth")
	private String dateOfBirth;
	@Column(name = "username")
	private String username;
	@Column(name = "email")
	private String email;
	@OneToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "address_id")
	private AddressEntity address;
	@OneToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "image_id")
	private UserImageEntity image;
	@Column(name = "user_status",nullable = false)
	private UserStatusEnum userStatus;
	@Column(name = "full_name")
	private String fullName;
}
