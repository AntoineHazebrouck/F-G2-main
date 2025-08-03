package poo.main;

import poo.criterion.CanBeCompared;

public interface Score<T extends Student> {

	public boolean validAllCriteria(Mat aMat);
	public Double getToCompareValue(CanBeCompared toCompare, Mat aMat);
	public boolean isTutor();
	public int getNbAbs();
	
	public default double getScore(Mat aMat) {
		double score;
		if (!this.isTutor()) {
			if (!this.validAllCriteria(aMat)) {
				score = -1; // on attribue un score eliminatoire si le tutore ne valide pas les critieres
			} else {
				score = (this.getToCompareValue(CanBeCompared.AVG, aMat)*aMat.getWeight(CanBeCompared.AVG))+(this.getNbAbs()*aMat.getWeight(CanBeCompared.ABS)); // Generation du score
			}	
		} else {
			if (!this.validAllCriteria(aMat)) {
				score = -1; // on attribue un score eliminatoire si le tutorant ne valide pas les criteres
			} else {
				score = (20-this.getToCompareValue(CanBeCompared.AVG, aMat))*aMat.getWeight(CanBeCompared.AVG)+(this.getNbAbs()*aMat.getWeight(CanBeCompared.ABS));
			}
		}
		return score;
	}
}
