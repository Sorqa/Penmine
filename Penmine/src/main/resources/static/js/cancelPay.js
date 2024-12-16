function cancelPay(element) {
    // data-* 속성 값을 가져옵니다.
    const amount = element.getAttribute('data-amount');
    const cancelAmount = element.getAttribute('data-cancelamount');
    const merchantUid = element.getAttribute('data-merchantuid');
    console.log(`Amount: ${amount}, cancelAmount: ${cancelAmount}, Merchant UID: ${merchantUid}`);
    const refundAmount = amount - cancelAmount;  // 환불 가능 금액 계산
    console.log(`Refund Amount: ${refundAmount}, Merchant UID: ${merchantUid}`);

    jQuery.ajax({
        url: "/pp/cancel",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify({
            merchant_uid: merchantUid, // 실제 가맹점 주문 고유 ID로 변경
            cancel_request_amount: refundAmount, // 환불 금액
            reason: "테스트 결제 환불" // 환불 사유
        }),
        dataType: "json",
        success: function(response) {
            if(response.error === "이미 전액환불된 주문입니다." || response.message === "이미 전액취소된 주문입니다."){
                alert('이미 전액환불된 주문입니다.');
            }else{
                $.ajax({
                    type: 'POST',
                    url: '/pp/refundPay',
                    data: {
                        imp_uid : response.response.imp_uid,
                        amount : response.response.amount
                    },
                    success: function (response) {
                        if (response){
                            alert('환불 되었습니다.');
                            location.href = '/index';
                        }else{
                            alert('환불 실패되었습니다. 다시 시도해주세요.');
                        }

                    },
                    error(err){
                        alert("실패했습니다");
                        console.log(err);
                    }
                })
            }
            console.log("response : {}",response);
        },
        error: function(xhr, status, error) {
            console.error("환불 실패", error);
        }
    });
}