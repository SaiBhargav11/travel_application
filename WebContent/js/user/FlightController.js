app.controller("FlightController",function($scope,$http,UserService,$window){
	
	$scope.flightForm={
			source: null,
			destination: null,
			flightNumber: null,
			arrival: null,
			departure: null,
			flightName: null,
			journeyDate: null,
			travelClass: null,
			quantity: null,
			bookingDate: null,
			price:null,
			message:null
	};
	$scope.init=function(){
		if(UserService.cities==null){
			$http.get(URI+"City/getCities").then(function(response){
				UserService.cities=response.data;
				console.log(UserService.cities);
			},function(response){
				console.log("getCities failed - backend not available");
			});
		}
		
		// Fetch all flights by default
		$http.get(URI+"Flight/getAll").then(function(response){
			$scope.results = response.data;
		}, function(response){
			console.log("Failed to fetch default flights");
		});
	}
	
	$scope.cities=UserService.cities;
	$scope.results=null;
	$scope.filterMaxPrice = 20000;
	$scope.filterAirline = "";

	$scope.customFlightFilter = function(flight) {
		if ($scope.filterAirline && flight.flightName !== $scope.filterAirline) {
			return false;
		}
		if ($scope.filterMaxPrice && flight.price > $scope.filterMaxPrice) {
			return false;
		}
		return true;
	};

	$scope.checkAvailability=function(){
		document.getElementById('loadingModal').style.display='block';
		$scope.flightForm.flightNumber=null;
		$scope.flightForm.flightName=null;
		$scope.flightForm.message=null;
		$scope.flightForm.bookingDate=null;
		$scope.flightForm.price=null;

		$scope.results=null;
		UserService.checkForHotels=$scope.checkForHotels;
		if($scope.flightForm.source==$scope.flightForm.destination){
			document.getElementById('loadingModal').style.display='none';
			swal({
  				title: "Same Source and Destination",
  				text: "You should rather look for a cab.",
  				icon: "error",
				});
		}
		else if($scope.flightForm.journeyDate<new Date(Date.now()-1000*60*60*24)){
			document.getElementById('loadingModal').style.display='none';
			swal({
  				title: "Invalid Date",
  				text: "We can't time travel, can we? ",
  				icon: "error",
				});
		}
		else{
			$scope.flightForm.journeyDate=$scope.flightForm.journeyDate.toLocaleString();
			var data=JSON.stringify($scope.flightForm);
			$http.post(URI+"Flight/checkAvailability",data)
			.then(function(response){
				$scope.results=response.data;
				document.getElementById('loadingModal').style.display='none';
			},function(response){
				document.getElementById('loadingModal').style.display='none';
				swal({
	  				title: response.data.message,
	  				icon: "error",
					});
			});
		}
	}

	$scope.book=function(input){
		$scope.hideResults(input);
		UserService.verifyLogin();
		if(UserService.loggedIn){
			$scope.flightForm=$scope.results[input];
			$scope.baseFare=$scope.flightForm.price*$scope.flightForm.quantity;
			if($scope.flightForm.travelClass=='economy'){
				$scope.gst=5;
			}
			else {
				$scope.gst=12;
			}
			$scope.totalFare=$scope.baseFare+($scope.gst*$scope.baseFare/100);
			$scope.passengerArray=[];
			for(i=0;i<$scope.results[input].quantity;i++){
				$scope.passengerArray.push(new Object());
				}
			document.getElementById('passengerModal').style.display='block';
			}
			else{
				$window.location.href="#/login";
				swal({
  				title: "Kindly login to continue!",
  				icon: "info",
				});
			}
		}

	$scope.proceedToPayment=function(){
			swal({
			  title: "Are you sure you wanna pay?",
  			icon: "warning",
  			buttons: true,
  			dangerMode: true,
			})
			.then((willPay) => {
  			if (willPay) {
  				$scope.flightForm.price=$scope.totalFare;
  				UserService.bookingType="flight";
  				UserService.passengerArray=$scope.passengerArray;
  				UserService.bookingObject=$scope.flightForm;
  				$window.location.href="#/payment";
  		} else {
    			swal("Payment not Successful. Please try again.");
  			}
		});
		}
		
	$scope.bookFlight=function(flight){
		UserService.verifyLogin();
		if(UserService.loggedIn){
			$scope.flightForm=flight;
			if(!$scope.flightForm.quantity) $scope.flightForm.quantity=1;
			$scope.baseFare=$scope.flightForm.price*$scope.flightForm.quantity;
			if($scope.flightForm.travelClass=='economy'){
				$scope.gst=5;
			} else {
				$scope.gst=12;
			}
			$scope.totalFare=$scope.baseFare+($scope.gst*$scope.baseFare/100);
			$scope.flightForm.price=$scope.totalFare;
			UserService.bookingType="flight";
			UserService.passengerArray=[];
			UserService.bookingObject=$scope.flightForm;
			$window.location.href="#/payment";
		} else {
			$window.location.href="#/login";
			swal({ title: "Kindly login to continue!", icon: "info" });
		}
	}

	$scope.showResults=function(input){
		console.log(input);
		if(input==0){
			document.getElementsByClassName('previousButton')[input].disabled='true';
		}
		if(input==$scope.results.length-1){
			document.getElementsByClassName('nextButton')[input].disabled='true';
		}
		document.getElementById(input).style.display='block';
	}
	
	$scope.hideResults=function(input){
		console.log(input);
		document.getElementById(input).style.display='none';
	}
	
	$scope.nextResult=function(input){
		console.log(input);
		if(input==$scope.results.length-2){
			document.getElementsByClassName('nextButton')[input+1].disabled='true';
		}
		if(input>0){
			document.getElementsByClassName('previousButton')[input+1].disabled='false';
		}
		document.getElementById(input).style.display='none';
		document.getElementById(input+1).style.display='block';
	}
	
	$scope.previousResult=function(input){
		console.log(input);
		if(input==0){
			document.getElementsByClassName('previousButton')[input].disabled='true';
		}
		if(input < $scope.results.length-1){
			document.getElementsByClassName('nextButton')[input].disabled='false';
		}
		document.getElementById(input).style.display='none';
		document.getElementById(input-1).style.display='block';
	}
});
