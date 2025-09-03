<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<style>
.capctha-box{
display:inline-box;
padding:10px;
border:1px solid black;
font-size:22px;
letter-spacing:4px;
font-weight:bold;
margin-right:10px;
}</style>
<body>
	<div id="captcha-container">
	<div class="captcha-box" id="captchaBox">ABC123</div>
	<button type="button" onclick="generateCaptcha()"> Refresh</button>
	</div>
	
	<script>
		let currentCaptcha = '';
		
		function generateCaptcha(){
			const chars='QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm0123456789';
			let captcha ='';
			for(let i = 0;i<6;i++){
				captcha += chars.charAt(Math.floor(Math.random() * chars.length));
			}
			currentCaptcha = captcha;
			document.getElementById('captchaBox').innerText = captcha;
			
		}
	
	</script>

</body>
</html>