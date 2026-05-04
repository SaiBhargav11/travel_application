app.controller("PaymentController",function($scope,$http,$window,UserService){
	
	$scope.paymentForm={
			amount:  null,
			cardNumber: null,
			cardType: null,
			cvv: null,
			cardholderName:null,
			cardExpiryDate:null
	};

	// Saved / demo test cards (matches payments.json seed data)
	$scope.savedCards = [
		{ cardholderName: "Supreet Singh Soni", cardNumber: "1234567891234567", last4: "4567", cardExpiryDate: "2029-12-31", cvv: "7",   cardType: "Credit" },
		{ cardholderName: "Tamanpreet Singh",   cardNumber: "123456789456789",  last4: "6789", cardExpiryDate: "2029-12-31", cvv: "456", cardType: "Debit"  },
		{ cardholderName: "Shriya Gupta",        cardNumber: "123456789741852",  last4: "1852", cardExpiryDate: "2029-12-31", cvv: "789", cardType: "Credit" }
	];
	$scope.selectedCard = null;
	$scope.showNewCardForm = false;

	$scope.selectCard = function(card) {
		$scope.selectedCard = card;
		$scope.showNewCardForm = false;
		$scope.paymentForm.cardNumber     = card.cardNumber;
		$scope.paymentForm.cardholderName = card.cardholderName;
		$scope.paymentForm.cardExpiryDate = card.cardExpiryDate;
		$scope.paymentForm.cvv            = card.cvv;
		$scope.paymentForm.cardType       = card.cardType;
	};

	$scope.clearForm = function() {
		$scope.paymentForm.cardNumber     = null;
		$scope.paymentForm.cardholderName = null;
		$scope.paymentForm.cardExpiryDate = null;
		$scope.paymentForm.cvv            = null;
	};

	$scope.startAddCard = function() {
		$scope.showNewCardForm = true;
		$scope.selectedCard = null;
		$scope.clearForm();
	};

	$scope.addCard = function() {
		if (!$scope.paymentForm.cardholderName || !$scope.paymentForm.cardNumber ||
			!$scope.paymentForm.cardExpiryDate || !$scope.paymentForm.cvv || !$scope.paymentForm.cardType) {
			swal({ title: "Please fill all card details", icon: "warning" });
			return;
		}
		var cardData = {
			cardholderName: $scope.paymentForm.cardholderName,
			cardNumber: ($scope.paymentForm.cardNumber || '').toString(),
			cardExpiryDate: $scope.paymentForm.cardExpiryDate,
			cvv: ($scope.paymentForm.cvv || '').toString(),
			cardType: $scope.paymentForm.cardType
		};
		$http.post(URI + "Payment/addCard", JSON.stringify(cardData)).then(function(response) {
			var num = cardData.cardNumber;
			var newCard = {
				cardholderName: cardData.cardholderName,
				cardNumber: cardData.cardNumber,
				last4: num.substring(num.length - 4),
				cardExpiryDate: cardData.cardExpiryDate,
				cvv: cardData.cvv,
				cardType: cardData.cardType
			};
			$scope.savedCards.push(newCard);
			$scope.showNewCardForm = false;
			$scope.selectCard(newCard);
			swal({
				title: "Card Saved Successfully!",
				text: "Your card has been saved. You can now proceed with the payment.",
				icon: "success"
			});
		}, function(response) {
			var msg = (response.data && response.data.message) ? response.data.message : "Failed to save card";
			swal({ title: msg, icon: "error" });
		});
	};

	$scope.init=function(){
		if(UserService.bookingObject!=null){
			$scope.paymentForm.amount=UserService.bookingObject.price;
			$scope.bookingType=UserService.bookingType;
		}
		else{
			// Allow direct access for testing – set a default amount
			$scope.paymentForm.amount=0;
			$scope.bookingType=null;
		}
		$scope.paymentForm.cardType="Credit";
		// Auto-select first saved card
		$scope.selectCard($scope.savedCards[0]);
	}
	
	
	$scope.pay=function(){
		if (!$scope.paymentForm.cardNumber || !$scope.paymentForm.cardholderName ||
			!$scope.paymentForm.cardExpiryDate || !$scope.paymentForm.cvv || !$scope.paymentForm.cardType) {
			swal({ title: "Please fill all card details", icon: "warning" });
			return;
		}
		if (!$scope.paymentForm.amount || $scope.paymentForm.amount <= 0) {
			swal({ title: "Invalid payment amount", icon: "warning" });
			return;
		}
		var payData = {
			cardNumber: ($scope.paymentForm.cardNumber||'').toString(),
			cardholderName: $scope.paymentForm.cardholderName,
			cardExpiryDate: $scope.paymentForm.cardExpiryDate,
			cvv: ($scope.paymentForm.cvv||'').toString(),
			cardType: $scope.paymentForm.cardType,
			amount: parseFloat($scope.paymentForm.amount)
		};
		$http.post(URI+"Payment/pay", JSON.stringify(payData)).then(function(response){
			if(response.data.message=='success'){
				swal({
					title: "Payment Successful!",
					text: "Your payment of \u20B9" + $scope.paymentForm.amount + " has been processed.",
					icon: "success"
				}).then(function(){
					if(UserService.bookingObject!=null && $scope.bookingType){
						$scope.confirmBooking();
					} else {
						$window.location.href="#/";
					}
				});
			}
		},function(response){
			var msg = (response.data && response.data.message) ? response.data.message : "Payment failed. Please check your card details.";
			swal({
				title: "Payment Failed",
				text: msg,
				icon: "error"
			});
		});
	}
	
	$scope.confirmBooking=function(){
		var data={"bookingObject":angular.toJson(UserService.bookingObject),"passengerArray":angular.toJson(UserService.passengerArray),"bookingType":UserService.bookingType,"userEmailId":UserService.emailId};
		if($scope.bookingType=='flight'){
		      $http.post(URI+"Flight/book",data).then(function(response){
		        UserService.booking=response.data;
				$window.location.href="#/fbd";
				UserService.bookingObject=null;
		      },function(response){
					swal(response.data.message);
					swal({
							title: "Payment Refund initiated",
							icon: "warning",
						});
		      });
		    }
		if($scope.bookingType=='train'){
		      $http.post(URI+"Train/book",data).then(function(response){
		        UserService.booking=response.data;
				$window.location.href="#/tbd";
				UserService.bookingObject=null;
		      },function(response){
					swal(response.data.message);
					swal({
							title: "Payment Refund initiated",
							icon: "warning",
						});
		      });
		    }
		if(UserService.bookingType=='bus'){
		      $http.post(URI+"Bus/book",data).then(function(response){
		        UserService.booking=response.data;
				$window.location.href="#/bbd";
				UserService.bookingObject=null;
		      },function(response){
					swal(response.data.message);
					swal({
							title: "Payment Refund initiated",
							icon: "warning",
						});
		      });
		    }
		if(UserService.bookingType=='hotel'){
		      $http.post(URI+"Hotel/book",data).then(function(response){
		        UserService.booking=response.data;
				$window.location.href="#/hbd";
				UserService.bookingObject=null;
		      },function(response){
					swal(response.data.message);
					swal({
							title: "Payment Refund initiated",
							icon: "warning",
						});
		      });
		    }
		if(UserService.bookingType=='cab'){
			$http.post(URI+"Cab/book",data).then(function(response){
		        UserService.booking=response.data;
				$window.location.href="#/cbd";
				UserService.bookingObject=null;
		      },function(response){
					swal(response.data.message);
					swal({
							title: "Payment Refund initiated",
							icon: "warning",
						});
		      });
		}
	}
});