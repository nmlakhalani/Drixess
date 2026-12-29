let selections=[];
let commitButton=document.getElementById("commit");
let isSecondSelected=false;
document.querySelectorAll("#board td:not(#num, #nil, td.count)").forEach(cell => {
	cell.addEventListener("click", () => {
		selections.push(cell.id);
		cell.style.background="yellow";	
		if(selections.length==3) {
			document.getElementById(selections[1]).style.background="";
			if(selections.length==1) { selections.shift(); } else {
			for(let i=0; i<selections.length; i++) document.getElementById(selections[i]).style.background="";
				selections=[];
			}
		}
	});
});
		
document.addEventListener('keydown', (e)=> {
	if(e.code==='Space') {
		e.preventDefault();
		commitMove();
	}
});
		
function commitMove() {
	if(selections.length==2) {
				
	}
}
