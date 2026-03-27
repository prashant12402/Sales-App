function savePurchaseOrder(){
        $.ajax({
            url: "/saveAllPurchaseOrders",
            type: "POST",
            contentType: "application/json",
            data: JSON.stringify(purchaseOrderDTOs),
            success: function(response) {
                Swal.fire({
                    title: 'Success!',
                    text: response,
                    icon: 'success',
                    confirmButtonText: 'OK'
                });
            },
            error: function(xhr, status, error) {
                console.error("Error: " + error);
                Swal.fire({
                    title: 'Error!',
                    text: "An error occurred: " + xhr.responseText,
                    icon: 'error',
                    confirmButtonText: 'OK'
                });
            }
        });
        
        }