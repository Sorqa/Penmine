package com.test.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private Long msId;               // MS_ID
    private String msTitle;          // MS_TITLE
    private String msContent;        // MS_CONTENT
    private String msImg;            // MS_IMG
    private int sender;              // SENDER
    private int receiver;            // RECEIVER
    private Date createdDt;          // CREATE_DT
    private int readYn;              // READ_YN
    private int deletedByReceiver;   // DELETEDBYRECEIVER
    private int deletedBySender;     // DELETEDBYSENDER
    private int isDeleted;           // ISDELETED
    private String senderName;
    private String receiverName;

}
